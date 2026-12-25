
package com.jxust.grade.service;

import com.jxust.grade.common.BizException;
import com.jxust.grade.dto.LoginDTO;
import com.jxust.grade.dto.PasswordDTO;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.SysUserMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.security.JwtTokenProvider;
import com.jxust.grade.security.LoginUser;
import com.jxust.grade.security.SecurityUtils;
import com.jxust.grade.vo.CaptchaVO;
import com.jxust.grade.vo.LoginVO;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String CAPTCHA_CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";

    private final SysUserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final StringRedisTemplate redisTemplate;

    public CaptchaVO captcha() {
        String code = randomCode(4);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set("captcha:" + uuid, code, 5, TimeUnit.MINUTES);
        return new CaptchaVO(uuid, "data:image/png;base64," + drawImage(code));
    }

    public LoginVO login(LoginDTO dto) {
        String cacheKey = "captcha:" + dto.getCaptchaUuid();
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached == null) {
            throw new BizException("验证码已过期，请点击图片刷新");
        }
        if (!cached.equalsIgnoreCase(dto.getCaptchaCode().trim())) {
            throw new BizException("验证码错误");
        }
        redisTemplate.delete(cacheKey);

        SysUser user = userMapper.selectByUsername(dto.getUsername().trim());
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException("账号已被禁用，请联系管理员");
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), null, user.getRealName(),
                user.getRoleCode(), user.getStatus());
        String token = tokenProvider.createToken(loginUser);

        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(update);

        LoginVO vo = buildVO(user, token);
        return vo;
    }

    public void logout(String authorization) {
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            return;
        }
        String token = authorization.substring(7);
        try {
            Claims claims = tokenProvider.parseToken(token);
            long remain = claims.getExpiration().getTime() - System.currentTimeMillis();
            if (remain > 1000) {
                redisTemplate.opsForValue().set("token:black:" + token, "1", remain, TimeUnit.MILLISECONDS);
            }
        } catch (Exception ignored) {
            // 令牌已失效时无需加入黑名单
        }
    }

    public LoginVO currentUser() {
        SysUser user = userMapper.selectDetail(SecurityUtils.getUserId());
        if (user == null) {
            throw new BizException(401, "用户不存在或登录已失效");
        }
        return buildVO(user, null);
    }

    public void changePassword(PasswordDTO dto) {
        SysUser user = userMapper.selectById(SecurityUtils.getUserId());
        if (user == null) {
            throw new BizException(401, "用户不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        if (dto.getOldPassword().equals(dto.getNewPassword())) {
            throw new BizException("新密码不能与原密码相同");
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(update);
    }

    private LoginVO buildVO(SysUser user, String token) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRoleCode(user.getRoleCode());
        vo.setRoleName(user.getRoleName());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        if ("STUDENT".equals(user.getRoleCode())) {
            Student student = studentMapper.selectByUserId(user.getId());
            vo.setBizId(student == null ? null : student.getId());
        } else if ("TEACHER".equals(user.getRoleCode())) {
            Teacher teacher = teacherMapper.selectByUserId(user.getId());
            vo.setBizId(teacher == null ? null : teacher.getId());
        }
        return vo;
    }

    private String randomCode(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(CAPTCHA_CHARS.charAt(random.nextInt(CAPTCHA_CHARS.length())));
        }
        return sb.toString();
    }

    private String drawImage(String code) {
        int width = 112;
        int height = 40;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        Random random = new Random();
        g.setColor(new Color(245, 247, 252));
        g.fillRect(0, 0, width, height);
        g.setFont(new Font("Arial", Font.BOLD, 26));
        for (int i = 0; i < 6; i++) {
            g.setColor(new Color(150 + random.nextInt(70), 160 + random.nextInt(60), 170 + random.nextInt(60)));
            g.drawLine(random.nextInt(width), random.nextInt(height), random.nextInt(width), random.nextInt(height));
        }
        for (int i = 0; i < code.length(); i++) {
            g.setColor(new Color(30 + random.nextInt(110), 50 + random.nextInt(100), 90 + random.nextInt(120)));
            g.drawString(String.valueOf(code.charAt(i)), 12 + i * 24, 29);
        }
        g.dispose();
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            throw new BizException("验证码生成失败");
        }
    }
}

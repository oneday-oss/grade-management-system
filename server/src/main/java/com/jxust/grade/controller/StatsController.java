
package com.jxust.grade.controller;

import com.jxust.grade.common.R;
import com.jxust.grade.entity.ScoreRecord;
import com.jxust.grade.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Map<String, Object>> overview() {
        return R.ok(statsService.overview());
    }

    @GetMapping("/course/{tcId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public R<Map<String, Object>> courseStats(@PathVariable Long tcId) {
        return R.ok(statsService.courseStats(tcId));
    }

    @GetMapping("/course/{tcId}/ranking")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public R<List<Map<String, Object>>> ranking(@PathVariable Long tcId) {
        return R.ok(statsService.courseRanking(tcId));
    }

    @GetMapping("/overall")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Map<String, Object>> overall(@RequestParam(required = false) Long semesterId,
                                          @RequestParam(required = false) Long collegeId,
                                          @RequestParam(required = false) Long courseId) {
        return R.ok(statsService.overallStats(semesterId, collegeId, courseId));
    }

    @GetMapping("/teacher/overview")
    @PreAuthorize("hasRole('TEACHER')")
    public R<Map<String, Object>> teacherOverview() {
        return R.ok(statsService.teacherOverview());
    }

    @GetMapping("/student/overview")
    @PreAuthorize("hasRole('STUDENT')")
    public R<Map<String, Object>> studentOverview() {
        return R.ok(statsService.studentOverview());
    }

    @GetMapping("/transcript")
    @PreAuthorize("hasRole('STUDENT')")
    public R<List<ScoreRecord>> transcript() {
        return R.ok(statsService.transcript());
    }
}

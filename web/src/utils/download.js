export async function downloadExcel(promise, fallbackName) {
  const response = await promise
  const disposition = response.headers['content-disposition'] || ''
  let filename = fallbackName
  const match = disposition.match(/filename\*=UTF-8''([^;]+)/i)
  if (match && match[1]) {
    filename = decodeURIComponent(match[1])
  }
  const blob = new Blob([response.data], {
    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
  })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(link.href)
}

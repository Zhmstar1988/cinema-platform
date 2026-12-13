# 安全测试

## 1. 扫描工具

| 工具 | 场景 | 频率 |
|------|------|------|
| Trivy | Docker 镜像漏洞 | 每次 CI |
| OWASP Dependency-Check | 依赖漏洞 | 每周 |
| SonarQube | 代码安全漏洞 | 每次 PR |
| Semgrep | SAST 静态分析 | 每次 CI |

## 2. 人工渗透测试点

- SQL 注入 (所有 Controller 参数)
- JWT 伪造 / 过期 / 空 Token
- 越权访问 (USER 访问 ADMIN 接口)
- 支付回调伪造
- Redis SSRF 利用
- 文件上传木马
- 短信验证码爆破

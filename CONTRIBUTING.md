# 贡献说明

感谢你愿意关注这个项目。

这个项目是一个 Java Web 学习交流项目，目标不是一开始就做成商业级系统，而是把眼镜店经营管理这个业务场景拆成一个可以阅读、运行、讨论和继续改造的项目。

## 欢迎的贡献

你可以参与：

- 提交 bug
- 优化 README
- 补充部署教程
- 优化前端页面
- 改进后端接口
- 补充数据库设计
- 提出功能建议
- 补充测试用例
- 改进代码注释和文档

## 提交 Issue

提交 Issue 时建议说明：

- 问题是什么
- 如何复现
- 期望结果
- 实际结果
- 运行环境
- 相关截图或日志

## 提交 Pull Request

提交 PR 前建议：

1. 确认代码可以编译。
2. 不要提交真实密码、密钥、服务器地址等敏感信息。
3. 尽量保持改动范围清晰。
4. 如果修改了功能，请补充说明或截图。

推荐提交信息风格：

```bash
feat: add customer search
fix: repair captcha validation
docs: update deployment guide
refactor: simplify sale order service
```

## 本地检查

```bash
mvn clean package -DskipTests
```

如果你只是修改文档，也可以直接提交文档变更。

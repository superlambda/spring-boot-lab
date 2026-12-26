# spring-boot-lab

基于 [Spring Boot 面试 20 例](docs/interview/spring-boot-interview-20-examples.md) 的手写实验工程。

## 基线

- Spring Boot 4.2.1（parent / BOM 统一管理依赖版本）
- Java 21（`java.version=21`，文档示例兼容 Java 17+，本机高版本 JDK 按 release 21 编译）
- Maven 3.10+

## 当前初始化

- 根目录 `pom.xml` 是只做聚合的 POM（`<packaging>pom</packaging>` + `<modules>`），用于 VS Code 导入与批量构建，不带 parent 和依赖。
- 每个实验目录（如 `ex01-a`）的 `pom.xml` 是文档中“独立实验公共 Maven 底座”的最小版本，只包含 `spring-boot-starter` 和 `spring-boot-starter-test`（test scope），需要额外依赖（Web、JPA、Security、WebFlux、Actuator 等）时按实验单独添加。
- 新增实验时：复制已有实验的 `pom.xml` 并把 `artifactId` 改成目录名，同时在根 `pom.xml` 的 `<modules>` 里加入 `<module>exNN-x</module>`。

## 运行方式

单测：

```bash
mvn test
```

指定测试类：

```bash
mvn -Dtest=Ex01ATest test
```

## 组织约定

- 每个 `exNN-x`（A/B/C/D）都是独立实验，使用独立工程与独立依赖集合，避免自动配置、`application.properties`、`AutoConfiguration.imports` 等互相影响。
- 实验按文档中的 Part 1–6 顺序推进：先 01–04（仅底座即可），再逐步加入各例声明的依赖。
- 需要资源的实验（如 ex01-d、ex16-c、ex18、ex19-c）在各自工程内放 `src/test/resources`，不提升到共享目录。
- 例 19-D 的 AOT / native 构建配置只保留在它自己的工程里。

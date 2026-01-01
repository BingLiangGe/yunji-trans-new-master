## module开发说明

#### 原则：

- 开发工具强制指定为：idea，实施管理为：依赖集中管理、源码版本控制、jdk为1.8、编码为UTF-8
- 所有实现项目必须可以打包成jar，所有本地暂未同步到中央仓库的module必须解决依赖问题，防止打包失败。
- 需要runJar的项目，必须指定mainClass，以便于maven打包
- 所有需要重复利用的、所有第三方服务的，必须编写具体的module
- 所有module必须指定上层依赖，且自有项目必须指定版本号，引用该项目时候必须版本号一致
- 资源使用兼容，对外api兼容，对内数据结构兼容（redis数据不变或变化redis数据key，更新完成后再删除过时key）

#### 实例：

聚合工程：
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <!--  此处引用父依赖为主项目  -->
    <parent>
        <artifactId>chengSite-springCloud</artifactId>
        <groupId>cn.acheng1314</groupId>
        <version>0.0.1-SNAPSHOT</version>
    </parent>
    <modelVersion>4.0.0</modelVersion>
    
    <!-- 具体项目相关信息 -->
    <artifactId>acheng-common</artifactId>
    <!--  打包方式，聚合工程为pom  -->
    <packaging>pom</packaging>
    <description>common</description>
    <properties>
        <acheng.common.version>0.0.1-SNAPSHOT</acheng.common.version>
    </properties>

    <!--  本聚合工程下的子项目  -->
    <modules>
        <module>common-core</module>
        <module>common-web</module>
        <module>common-trans</module>
    </modules>
</project>
```

子项目：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <!--  此处引用父依赖为上层聚合项目  -->
    <parent>
        <artifactId>acheng-common</artifactId>
        <groupId>cn.acheng1314</groupId>
        <version>0.0.1-SNAPSHOT</version>
    </parent>
    <modelVersion>4.0.0</modelVersion>
    
    <artifactId>common-core</artifactId>
    <!--  指定打包方式为：jar  -->
    <packaging>jar</packaging>
    <version>${acheng.common.version}</version>
    <dependencies>

        <!--  使用dependencyManagement添加的依赖，可以忽略具体版本号  -->
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-web</artifactId>
        </dependency>

        <!--  单独添加的依赖，必须指定版本，切要符合版本集中管理原则  -->
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-extension</artifactId>
            <version>${mybatis_plus_extension_version}</version>
        </dependency>
    </dependencies>


</project>
```

#### 版本控制要点

- 版本控制客户端为：git

- 提交必须有提交说明，格式为：编码作者名 编码说明
    - 说明必须尽可能详细

- 开发模式为：master/dev模型，dev分支需要具体对应到项目，比如说翻译机为dev_trans

- 封版必须单独在对应分支封版，必须提交数据库文件，数据库变更需要对应记录


#### 项目开发要点

- 需求研讨，所有开发必须跟产品确认拍板签字确认
- 功能开发，必须有相应的开发说明，代码注释不能缺少，复杂功能必须有项目结构图、架构设计图、uml图和时序图。
- 项目分析，复杂功能如何设计，带来什么好处，达到什么目标，必须把这个核心要点表达清楚，且经过讨论可行性后再开始研发（可能需要写出demo工程）。
- 周报提交，简明扼要的描述本周工作，做了什么，达到什么效果，是否经过确认。
- 项目自测，所有开发必须符合具体业务，且经过自测功能一切正常，重点功能模块需要考虑压测，测试结果必须反馈。
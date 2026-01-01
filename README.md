### 1、部署架构要求
> > 端口范围必须在 30000-32767 之间

<table>
  <tr>
    <th>环境</th>
    <th>中间件</th>
    <th>地址</th>
    <th>端口</th>
    <th>描述</th>
  </tr>
 <tr>
    <td>测试环境</td>
    <td> mysql </td>
    <td><a href="#">test.mysql.szyunjizn.info</a></td>
    <td><a href="#"> 3306 </a></td>
    <td>测试</td>
  </tr>
  <tr>
    <td>测试环境</td>
    <td> redis </td>
    <td><a href="#">test.redis.szyunjizn.info</a></td>
    <td><a href="#"> 6379 </a></td>
    <td>测试</td>
  </tr>
  <tr>
    <td>测试环境</td>
    <td> nacos </td>
    <td><a href="#">test.nacos.szyunjizn.info</a></td>
    <td><a href="#"> 8848 </a></td>
    <td>测试</td>
  </tr>
  <tr>
    <td>测试环境</td>
    <td> mongodb </td>
    <td><a href="#">test.mongodb.szyunjizn.info</a></td>
    <td><a href="#"> 27017 </a></td>
    <td>测试</td>
  </tr>
  <tr>
    <td>测试环境</td>
    <td> rabbitmq </td>
    <td><a href="#">test.rabbitmq.szyunjizn.info</a></td>
    <td><a href="#"> 15672/1883 </a></td>
    <td>测试</td>
  </tr>
</table>

<table>
  <tr>
    <th>环境</th>
    <th>中间件</th>
    <th>地址</th>
    <th>端口</th>
    <th>描述</th>
  </tr>
  <tr>
    <td>生产环境</td>
    <td> redis </td>
    <td><a href="#">product.redis.szyunjizn.info</a></td>
    <td><a href="#"> 6379 </a></td>
    <td>生产</td>
  </tr>
  <tr>
    <td>生产环境</td>
    <td> nacos </td>
    <td><a href="#">product.nacos.szyunjizn.info</a></td>
    <td><a href="#"> 8848 </a></td>
    <td>生产</td>
  </tr>
  <tr>
    <td>生产环境</td>
    <td> mongodb </td>
    <td><a href="#">product.mongodb.szyunjizn.info</a></td>
    <td><a href="#"> 27017 </a></td>
    <td>生产</td>
  </tr>
  <tr>
    <td>生产环境</td>
    <td> rabbitmq </td>
    <td><a href="#">product.rabbitmq.szyunjizn.info</a></td>
    <td><a href="#"> 15672/1883 </a></td>
    <td>生产</td>
  </tr>
</table>

### 2、项目端口分配：
<table>
  <tr>
    <th>序号</th>
    <th>项目名称</th>
    <th>分配端口</th>
    <th>WS端口</th>
    <th>DataBase</th>
    <th>部署架构</th>
  </tr>

  <tr>
    <td> 1 </td>
    <td>《AI Smart项目》</td>
    <td><a href="#">30100 - 30129</a></td>
    <td><a href="#"> 30129 </a></td>
    <td><a href="#"> 1 </a></td>
    <td>CICD+K8S</td>
  </tr>

  <tr>
    <td> 2 </td>
    <td>《鲸鲮会议项目》</td>
    <td><a href="#">30130 - 30169</a></td>
    <td><a href="#"> 30169 </a></td>
    <td><a href="#"> 2 </a></td>
    <td>CICD+K8S</td>
  </tr>

  <tr>
    <td> 3 </td>
    <td>《国际视频会议》</td>
    <td><a href="#">30170 - 30199</a></td>
    <td><a href="#"> 30199 </a></td>
    <td><a href="#"> 3 </a></td>
    <td>CICD+K8S</td>
  </tr>

  <tr>
    <td> 4 </td>
    <td>《扫描笔项目》</td>
    <td><a href="#">30200 - 30229</a></td>
    <td><a href="#"> 30229 </a></td>
    <td><a href="#"> 4 </a></td>
    <td>CICD+K8S</td>
  </tr>

  <tr>
    <td> 5 </td>
    <td>《智能文档翻译》</td>
    <td><a href="#">30230 - 30269</a></td>
    <td><a href="#"> 30269 </a></td>
    <td><a href="#"> 5 </a></td>
    <td>CICD+K8S</td>
  </tr>

  <tr>
    <td> 6 </td>
    <td>《QA+ERP项目》</td>
    <td><a href="#">30300 - 30329</a></td>
    <td><a href="#"> 30329 </a></td>
    <td><a href="#"> 6 </a></td>
    <td>CICD+K8S</td>
  </tr>

 <tr>
    <td> 7 </td>
    <td>《翻译API项目》</td>
    <td><a href="#">30330 - 30359</a></td>
    <td><a href="#"> 30359 </a></td>
    <td><a href="#"> 7 </a></td>
    <td>CICD+K8S</td>
  </tr>

  <tr>
    <td> 8 </td>
    <td>《打米机器APP》</td>
    <td><a href="#">30600 - 30629</a></td>
    <td><a href="#"> 30629 </a></td>
    <td><a href="#"> 8 </a></td>
    <td>CICD+K8S</td>
  </tr>

  <tr>
    <td> 9 </td>
    <td>《打米机器agent》</td>
    <td><a href="#">30630 - 30659</a></td>
    <td><a href="#"> 30659 </a></td>
    <td><a href="#"> 9 </a></td>
    <td>CICD+K8S</td>
  </tr>

  <tr>
    <td> 10 </td>
    <td>《打米机器cms》</td>
    <td><a href="#">30660 - 30689</a></td>
    <td><a href="#"> 30689 </a></td>
    <td><a href="#"> 10 </a></td>
    <td>CICD+K8S</td>
  </tr>

  <tr>
    <td> 11 </td>
    <td>《小酮项目》</td>
    <td><a href="#">0 - 0</a></td>
    <td><a href="#"> 0 </a></td>
    <td><a href="#"> 11 </a></td>
    <td>jar+手动</td>
  </tr>
  <tr>
    <td> 12 </td>
    <td>《KT翻译项目》</td>
    <td><a href="#">0 - 0</a></td>
    <td><a href="#"> 0 </a></td>
    <td><a href="#"> 12 </a></td>
    <td>jar+手动</td>
  </tr>
  <tr>
    <td> 13 </td>
    <td>《云管家/云集翻译系统》</td>
    <td><a href="#">0 - 0</a></td>
    <td><a href="#"> 0 </a></td>
    <td><a href="#"> 13 </a></td>
    <td>jar+手动</td>
  </tr>
</table>

# 数据库
``sql
    url: jdbc:mysql://yunji-db1.mysql.rds.aliyuncs.com:13306/p_yj_trans?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
    username: p_yj_trans
    password: p_yj_trans@trRYMDZxSansj61N
``




# springboot2-kotlin

#### 介绍
springCloud实现，app、admin服务负责包装业务。
- 服务开放，服务对服务之间互相开放。
- 线上发布需要关闭对应端口的外部访问。或者app和admin单独架设服务器提供对外服务。

#### 软件架构
语言：JAVA

框架：springCloud + mybatis-plus + HikariDataSource

具体版本：
- springCloud Hoxton.SR1
- mybstis-plus 3.1.2
- mybatis-spring 2.0.1
- druid-spring-boot-starter 1.1.20

组件：
- eureka 注册中心
- config 配置中心
- gateway 网关（可对外开放）
- system 后台操作中心
- user 用户中心
- admin 后台管理系统
- app 移动端开放平台

#### 安装教程

1.  推荐使用git+Jenkins持续集成
2.  在Jenkins中首先配置主项目，每次发版必须更新主项目，先clean再package
3.  接着发布其他项目
4.  项目启动顺序为：eureka -> config -> gateway -> 其他
5.  项目发版，必须有发版说明，对应需要完善开发说明和数据库操作说明，且在git上有完整封版分支

#### 数据库操作说明

1.  数据库使用mysql，目前主要流行5.7和8，本项目推荐使用5.7,8的数据库费用较高，性能相差不大
2.  禁止在项目的mapper中使用```select * ``语句，如有需要，请在mapper中配置vo、dto等等相关包装类
3.  单表操作必须使用mybatis-plus3的相关单表操作语句如```this.getOne(Wrappers.<AdminUser>lambdaQuery().eq(AdminUser::getLoginName, userLogin))```
4.  数据库索引设计，最小覆盖原则、细化索引粒度、sql语句索引从左到右覆盖
5.  数据库操作必须记录，且数据库表设计讲究字段适度冗余、不可拆解、增量很小的表使用自增主键，增量较大的需要自定义主键（禁止直接使用uuid和md5，推荐使用雪花算法）
6.  数据库事物回滚严禁滥用，在项目中，多考虑状态补偿，而不是错误回滚，防止数据丢失。
7.  **禁止在循环中调用数据库,同一个接口中调用同一个表超过三次必须优化.**
8.  原则上禁止使用触发器和视图,简单业务尽量单表操作!
9.  所有数据库表，均有时间标志如下：
```sql
    create_time timestamp default CURRENT_TIMESTAMP null comment '创建时间',
    update_time timestamp                           null on update CURRENT_TIMESTAMP comment '更新时间',
```

#### 业务开发说明

1.  复杂业务，必须使用多层service嵌套解除业务耦合，比如说在支付项目中，第三方支付sdk接入有util，接着有基本业务包装，再到上面有对应的wrapper类进行具体项目业务包装落地，严禁面条代码。
2.  每个项目模块必须经过测试，单元测试和接口测试，功能完成后严禁出现nullPointException。
3.  项目中的必须有测试覆盖率，单元测试代码禁止提交，但是在合适的时候需要有对应的测试覆盖文档。
4.  每一个复杂的功能模块完成，必须有对应的说明文档，文档缺失导致项目线上故障无法处理，这个不允许存在。
5.  禁止使用基础数据类型，禁止使用DateTime等等不安全时间对象，数据库到业务实现统一采用时间相关数据格式严禁使用整数以及相关类型来表达时间。


#### 模块开发需求说明

1.  项目中，按照功能进行服务拆分，比如说用户中心、后台管理系统、APP接口服务等等
2.  项目需求，不合理的地方要及时的反馈说明，但是在开发阶段，需要多考虑用户实际需求，而不是开发需求
3.  严禁滥用redis，比如说在秒杀业务中常见会有redis存储秒杀商品，禁止每个商品一个kv记录，应该多个商品公用一个list的kv记录，使用lua脚本来获取单元元素保证原子性
4.  自建缓存，必须考虑缓存一致性，如在后台系统中管理员权限被变更后，数据必须一致同步，可清清除缓存强制下线，也可动态刷新，严禁数据不一致。
5.  代码检查使用阿里巴巴代码规范插件，一切项目都是使用idea开发，eclipse请自行维护项目组织关系
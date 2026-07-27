# Common-Util 公共工具类库设计文档

- **日期**: 2026-07-27
- **状态**: 已确认

---

## 1. 项目概述

创建一个 Maven 单模块 Java 工具类库，涵盖日常开发中高频使用的公共工具，供后续项目复制使用。所有工具类需编写完善的方法注释（中文），说明方法用途和应用场景。

- **目标**: 实用、轻量、开箱即用
- **原则**: 内部方法返回默认值不抛异常；依赖成熟第三方库避免造轮子；代码风格统一

## 2. Maven 坐标

| 项 | 值 |
|---|-----|
| groupId | `com.unnoy` |
| artifactId | `common-util` |
| version | `1.0.0` |
| JDK | 8 |
| 构建工具 | Maven |

## 3. 项目结构

```
common-util/
├── pom.xml
└── src/
    ├── main/java/com/unnoy/util/
    │   ├── string/         # StringUtil, RegexUtil
    │   ├── date/           # DateUtil, DateStyle
    │   ├── http/           # HttpClientUtil, HttpClientResult
    │   ├── json/           # JsonUtil
    │   ├── crypto/         # MD5Util, SHAUtil, HmacUtil, Base64Util, AESUtil, RSAUtil
    │   ├── io/             # FileUtil, StreamUtil
    │   ├── excel/          # ExcelUtil
    │   ├── db/             # DbUtil, DruidUtil
    │   ├── collection/     # CollectionUtil
    │   ├── bean/           # BeanUtil
    │   ├── config/         # PropertiesUtil
    │   ├── sort/           # SortUtil
    │   ├── random/         # RandomUtil
    │   ├── net/            # IPUtil
    │   └── validate/       # ValidateUtil
    └── test/java/com/unnoy/util/
        └── (对应测试类)
```

## 4. 依赖

| 依赖 | 版本 | 用途 |
|------|------|------|
| commons-lang3 | 3.12.0 | 字符串/反射增强基础 |
| httpclient | 4.5.14 | HTTP 请求 |
| fastjson2 | 2.0.53 | JSON 处理 |
| poi-ooxml | 5.2.5 | Excel 读写（仅 ExcelUtil 使用） |
| druid | 1.2.23 | 数据库连接池（仅 DruidUtil 使用） |
| junit | 4.13.2 | 单元测试（test scope） |

## 5. 工具类详细设计

### 5.1 StringUtil — 字符串处理

```
方法分类：
  判空: isEmpty / isNotEmpty / isBlank / isNotBlank / hasText
  默认值: defaultString / defaultIfBlank / defaultIfEmpty
  转换: toInt / toLong / toDouble / toBoolean
  集合互转: join / splitToList / splitToMap / convertForSqlIn
  提取: extractNumber / extractFirstInt / extractPrice / substringBetween
  判断: isNumeric / containsChinese / isChinese
  随机/编码: randomNumeric / randomAlpha / randomAlphanumeric / unicodeToString / stringToUnicode
```

### 5.2 RegexUtil — 正则工具

```
正则匹配: isMatch / matchFirst / matchAll / matchGroup
格式校验: isEmail / isMobile / isIP / isURL / isIdCard18 / isPostalCode
```

### 5.3 DateUtil — 日期时间

```
解析: parse(自动识别格式) / parse(pattern) / parse(DateStyle)
格式化: format / formatNow
转换: convert (字符串格式互转)
字段: getYear / getMonth / getDay / getHour / getMinute / getSecond
加减: addYears / addMonths / addDays / addHours / addMinutes / addSeconds
间隔: intervalDays / intervalHours / intervalMinutes
星期: getDayOfWeek(1=周一…7=周日) / getDayOfWeekCn
边界: beginOfDay / endOfDay / beginOfMonth / endOfMonth / beginOfYear
判断: isLeapYear / isSameDay
快捷: today() / now() / todayDate()
线程安全: ThreadLocal<SimpleDateFormat>
```

### 5.4 DateStyle — 日期格式枚举

```
YYYY_MM_DD, YYYY_M_D, YYYYMMDD, YYYYMMDDHHMMSS
YYYY_MM_DD_HH_MM_SS, YYYY_MM_DD_HH_MM_SS_SSS
HH_MM_SS, HHMMSS, YYYYMM, YYYY_MM
```

### 5.5 HttpClientUtil — HTTP 请求

```
GET/POST/PUT/DELETE 全系列
POST 支持: 表单(post) / JSON(postJson) / XML(postByXml)
GET 支持: 带实体体的 GET(getByJson, 用于复杂查询)
文件: upload(上传) / download(下载二进制/到文件)
内部连接池: maxTotal=200, defaultMaxPerRoute=100
超时: connect=10s, request=10s, socket=10s, 重试2次
```

### 5.6 HttpClientResult — 响应封装

```
字段: code(状态码) / content(响应体) / headers(响应头)
判断: isSuccess(2xx) / isOk(200) / isClientError(4xx) / isServerError(5xx)
```

### 5.7 JsonUtil — JSON 处理 (fastjson2)

```
对象↔JSON: toJson / toPrettyJson / toBean / toList
JSON↔Map/List: toMap / toList
取值: getString / getInt / getLong / getDouble / getBoolean / getObject
Map↔Bean: mapToBean / beanToMap
判断: isValidJson / isJsonArray / isJsonObject
异常处理: 取值方法内部捕获返回默认值，不抛异常
```

### 5.8 加密工具（全部基于 JDK javax.crypto / java.security）

```
MD5Util: md5(字符串/加盐/文件/流/byte[])
SHAUtil: sha1 / sha256 / sha512 (字符串/文件/流)
HmacUtil: hmacSHA1 / hmacSHA256
Base64Util: encode / decode / encodeSafe(URL安全) / decodeToBytes
AESUtil: encrypt / decrypt + generateKey
  - 加密结果返回 Base64 字符串
  - 密钥通过 Base64 字符串传递，方便配置文件存储
RSAUtil: generateKeyPair / encryptByPublicKey / decryptByPrivateKey
  / encryptByPrivateKey / decryptByPublicKey / sign / verify
结果格式: MD5/SHA/Hmac → Hex小写; AES/RSA → Base64
```

### 5.9 FileUtil — 文件操作

```
读写: readToString / readLines / readToBytes / writeString / writeLines / writeBytes
复制/移动/删除: copyFile / copyDir / moveFile / moveDir / deleteFile / deleteDir / cleanDir
创建: createDir / createFile / createTempFile
信息: getExtension / getNameWithoutExtension / getSize / getSizeString / exists
遍历: listFiles / walk(回调式)
判断: isFileEmpty
编码: 默认 UTF-8
```

### 5.10 StreamUtil — 流工具

```
转换: toByteArray / toString / toInputStream
复制: copy(inputStream → outputStream)
关闭: closeQuietly(可变参数安全关闭多个流)
```

### 5.11 ExcelUtil — Excel 操作

```
读取: read(全文本) / readWithHeader(首行为Map key)
写入: write / writeWithHeader / writeBeans(反射取属性)
模板: writeFromTemplate(${key}占位符替换)
工具: isXlsx / sheetCount / sheetNames
依赖: poi-ooxml 5.2.5
```

### 5.12 DbUtil — 数据库操作

```
连接: getConnection
关闭: close / closeQuietly
事务: beginTransaction / commit / rollback / rollbackQuietly
查询: query(→List<Map>) / queryOne / queryBeans(反射映射) / queryBean / queryCount
更新: execute / batchExecute / insertAndReturnKey
Bean映射: 列名下划线自动转驼峰(user_name → userName)
```

### 5.13 DruidUtil — 连接池

```
创建: createDataSource(url,user,password) / createDataSource(Properties)
获取: getConnection
关闭: close
依赖: druid 1.2.23 (可选)
```

### 5.14 CollectionUtil — 集合操作

```
判空: isEmpty / isNotEmpty
集合运算: intersection(交集) / union(并集) / subtract(差集)
分块/分页: partition / page
排序: sort
```

### 5.15 BeanUtil — 对象属性工具

```
拷贝: copyProperties(源→目标) / copyProperties(源→新对象)
Map互转: toMap / toBean
属性操作: setProperty / getProperty
依赖: commons-lang3 反射
```

### 5.16 其他小工具

```
PropertiesUtil: load / getString / getInt / getBoolean
SortUtil: bubbleSort / quickSort / binarySearch
RandomUtil: uuid / randomNumeric / randomAlpha / randomInt / randomElement
  - ThreadLocalRandom 保证并发性能
IPUtil: getLocalIp / getLocalHostName / isInternalIp / isValidIp / ipToLong / longToIp
ValidateUtil: notNull / notEmpty / notBlank / isTrue / isEmail / isMobile / isIdCard / isUrl
  - isXxx 格式校验委托 RegexUtil
```

## 6. 代码规范

- 所有 public static 方法必须有中文 Javadoc 注释，包含：方法功能说明、应用场景描述、参数含义、返回值说明
- 每个类的顶部有类级别注释，说明该工具类适用场景
- 方法命名风格：get/set、is(布尔判断)、to(转换)、extract(提取)
- 转换类方法不抛异常，返回安全的默认值（0/""/false/null）
- 内部使用 final 常量和 ThreadLocal 确保线程安全
- 中文注释统一、缩进统一、代码行宽不超过 120 字符

## 7. 测试策略

- 每个工具类对应一个测试类
- 覆盖正常路径和边界条件（null、空字符串、空集合、极端值）
- 加密工具测试加解密往返一致性
- HTTP 模块优先 mock，不做真实网络依赖

## 8. 范围说明（不包含）

- 不包含复杂 ORM 框架
- 不包含分布式相关（RPC、消息队列、缓存等）
- 不包含农历、节假日等业务日历
- 不包含第三方平台 SDK 封装（微信、支付宝等）
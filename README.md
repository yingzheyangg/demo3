# 天气APP说明

## 1. 项目概述

本项目是一个基于Android平台的天气查询应用，集成高德地图天气API，提供实时天气信息和未来天气预报功能。用户可以通过选择不同城市来查看对应的天气数据，包括当前温度、天气状况、风力风向等详细信息。

## 2. 功能目标

### 2.1 核心功能

* **城市选择**: 支持北京、上海、广州、深圳四个主要城市的切换

* **实时天气**: 显示当前城市的实时温度、湿度、风向风力等基础天气信息

* **天气预报**: 提供未来几天的天气预报(API接口只能获取四天的天气信息)，包括白天/夜间天气状况、温度范围、风力等级

* **界面切换**: 通过TabLayout实现城市页面和预报页面的切换

### 2.2 用户体验目标

* 简洁直观的用户界面，采用Material Design设计规范

* 快速响应的天气数据加载和展示

* 城市切换时的实时数据更新

## 3. 流程节点

### 3.1 应用启动流程

```mermaid
graph TD
    A[应用启动] --> B[MainActivity初始化]
    B --> C[设置ViewPager2适配器]
    C --> D[配置TabLayout]
    D --> E[默认显示城市页面]
    E --> F[加载当前城市天气数据]
```

### 3.2 天气数据获取流程

```mermaid
graph TD
    A[城市选择/切换] --> B[获取城市编码adcode]
    B --> C[调用高德天气API]
    C --> D[网络请求处理]
    D --> E{请求结果}
    E -->|成功| F[解析JSON数据]
    E -->|失败| G[错误处理]
    F --> H[更新UI显示]
    G --> I[保持原有数据]
```

### 3.3 页面切换流程

```mermaid
graph TD
    A[用户点击Tab] --> B[ViewPager2切换Fragment]
    B --> C{目标页面}
    C -->|城市页面| D[CityFragment]
    C -->|预报页面| E[ForecastFragment]
    D --> F[显示实时天气+今日预报]
    E --> G[显示未来几天预报列表]
```

## 4. 技术实现方法

### 4.1 开发环境与技术栈

* **开发语言**: Kotlin

* **构建工具**: Gradle with Kotlin DSL

* **最低支持版本**: Android API 24 (Android 7.0)

* **目标版本**: Android API 36

* **JVM目标版本**: 11

### 4.2 核心依赖库

```kotlin
// UI组件
implementation("androidx.appcompat:appcompat:1.7.0")
implementation("com.google.android.material:material:1.12.0")
implementation("androidx.viewpager2:viewpager2:1.1.0")
implementation("androidx.recyclerview:recyclerview:1.3.2")
implementation("androidx.cardview:cardview:1.0.0")

// 网络请求
implementation("com.squareup.okhttp3:okhttp:4.12.0")

// JSON解析
implementation("com.google.code.gson:gson:2.10.1")
```

### 4.3 架构设计

#### 4.3.1 数据层

* **WeatherRepository**

  * 封装天气数据获取，统一调用`GaodeWeatherApi`

  * 提供`fetchLiveWeather(adcode)`与`fetchForecast(adcode)`

* **数据模型**

  * `LiveWeatherResponse/LiveWeather`

  * `ForecastResponse/Forecast/Cast`

#### 4.3.2 网络层

* **GaodeWeatherApi**: 单例模式封装高德天气API调用

  * 使用OkHttp进行网络请求

  * 实现耗时统计拦截器，记录请求性能

  * 统一异常处理和主线程回调

  * 支持实时天气和预报天气两种API调用

#### 4.3.3 表现层与状态层（MVVM）

* **ViewModel：CityViewModel**

  * 管理`selectedCity`、`liveWeather`、`forecast`的`LiveData`

  * 暴露`setCity(name)`触发数据刷新与状态更新

* **MainActivity**

  * 持有`ViewPager2`与`TabLayout`

* **CityFragment**

  * 通过`activityViewModels()`共享`CityViewModel`

  * 观察`LiveData`并进行渲染（订阅式）

* **ForecastFragment**

  * 观察`selectedCity`与`forecast`，更新标题和列表

#### 4.3.4 工具类

* **TimingInterceptor**: OkHttp拦截器

  * 记录每个网络请求的耗时

  * 提供详细的请求日志信息

  * 监控请求成功/失败状态

### 4.4 API接口设计

#### 4.4.1 实时天气API

* **URL**: `https://restapi.amap.com/v3/weather/weatherInfo`

* **参数**:

  * `extensions=base` (基础数据)

  * `city={adcode}` (城市编码)

  * `key={API_KEY}` (高德API密钥)

#### 4.4.2 预报天气API

* **URL**: `https://restapi.amap.com/v3/weather/weatherInfo`

* **参数**:

  * `extensions=all` (完整数据)

  * `city={adcode}` (城市编码)

  * `key={API_KEY}` (高德API密钥)

### 4.5 数据流设计（MVVM）

```
用户操作（选择城市）
→ CityViewModel.setCity(name)
→ 计算adcode并调用WeatherRepository
→ GaodeWeatherApi请求与解析
→ ViewModel更新LiveData（liveWeather/forecast）
→ Fragment订阅更新并渲染UI
```

### 4.6 错误处理策略

* **网络异常**: 静默处理，保持原有数据显示

* **API错误**: 检查status状态码，忽略空数据响应

* **解析异常**: 捕获Gson解析错误，避免应用崩溃

* **权限管理**: 仅申请必要的网络权限

### 4.7 性能优化

* **OkHttp连接池复用**: 减少网络连接建立开销

* **主线程Handler**: 确保UI更新在主线程执行

* **Fragment生命周期管理**: 合理注册/注销观察者，避免内存泄漏

* **ViewHolder模式**: RecyclerView适配器采用高效的数据绑定方式

## 5. 项目结构

```
app/
├── src/main/
│   ├── java/com/example/demo3/
│   │   ├── ui/
│   │   │   ├── MainActivity.kt          # 主活动
│   │   │   ├── CityFragment.kt          # 城市天气页面
│   │   │   ├── ForecastFragment.kt      # 预报天气页面
│   │   │   └── adapter/
│   │   │       └── ForecastAdapter.kt   # 预报列表适配器
│   │   ├── network/
│   │   │   └── GaodeWeatherApi.kt       # 天气API封装
│   │   ├── data/
│   │   │   ├── WeatherRepository.kt     # 仓库层
│   │   │   └── model/
│   │   │       └── Modes.kt             # 数据模型定义
│   │   ├── viewmodel/
│   │        └── CityViewModel.kt         # ViewModel层
│   │          
│   ├── res/
│   │   ├── layout/                      # 页面布局文件
│   │   ├── drawable/                    # 图形资源
│   │   └── values/                      # 样式和字符串资源
│   └── AndroidManifest.xml              # 应用配置
└── build.gradle.kts                     # 构建配置
```

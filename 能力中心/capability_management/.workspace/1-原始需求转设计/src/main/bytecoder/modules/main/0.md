# 曲尺数据标注平台 - 能力中心 - 能力管理

## 1. 模块概述

能力管理是能力中心的子模块，主要负责管理AI能力（包括创建、编辑、发布、禁用、删除能力，以及版本管理）。

<!-- **可见性**
此模块**仅超级管理员和机构管理员可见** -->

---

## 2. 数据表关联关系

```
organization（机构表）
    │
    ├── sys_user（用户表）─ created_by ─→ capability、capability_version
    │
    ├── capability（能力表）
    │       ├── default_version_id ─→ capability_version（默认版本）
    │       ├── template_type ─→ tool（模板类型，获取template_name）
    │       ├── input_dataset_type ─→ file_type（输入类型名称，通过file_type_id关联）
    │       ├── output_dataset_type ─→ file_type（输出类型名称，通过file_type_id关联）
    │       └── 标签关联tag表（tag_type=3）
    │
    ├── capability_version（能力版本表）
    │       ├── capability_id ─→ capability
    │       ├── model_id ─→ model（当model_config_type=1时）
    │       └── org_id
    │
    ├── model（模型表）
    │
    ├── dataset（数据集表）─ capability_run_log关联
    │
    └── file_type（文件类型表）
```

---

## 3. 版本列表页

### 3.1 页面布局



### 3.2 数据来源

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------|
| 能力名称 | capability表 | capability_name | 获取当前能力的 `capability_name` |
| 能力描述 | capability表 | description | 获取当前能力的 `description` |
| 版本列表-版本号 | capability_version表 | version_no | 获取，筛选 `capability_id=当前能力ID` 且 `is_deleted=0` |
| 版本列表-版本别名 | capability_version表 | version_alias | 获取 |
| 版本列表-默认版本 | capability_version表 | is_default | 获取后枚举转换 {0:"否",1:"是"} |
| 版本列表-创建人 | sys_user表 | real_name | 通过 `capability_version.created_by=sys_user.id` 获取 |
| 版本列表-创建时间 | capability_version表 | created_time | 获取后格式化为 yyyy-MM-dd HH:mm:ss |
| 版本列表-状态 | capability_version表 | version_status | 获取后枚举转换 {0:"启用",1:"禁用"} |
| 版本列表-操作按钮 | - | - | 根据状态和是否默认显示 |

### 3.3 交互逻辑

* 点击面包屑`能力列表`，返回`能力列表页`
* 输入`版本别名`搜索条件，点击搜索按钮按 `capability_version.version_alias` 模糊筛选
* 鼠标悬浮在版本列表数据行时，数据行背景色变浅
* 点击`新建`按钮
    * 跳转至`新建版本页`
    * 传递 `capability.id`
* 点击`编辑`按钮
    * 跳转至`编辑版本页`（新建版本页样式）
    * 传递 `capability_version.id`
* 点击`详情`按钮
    * 弹出`版本详情遮罩窗口`
* 点击`···`按钮
    * 当当状态未启用中时，展示"设为默认版本"、"禁用"、"删除"
        * 点击"设为默认版本"，弹出`设为默认版本确认弹窗`，确认后设为默认版本
        * 点击"禁用"，弹出`禁用版本确认弹窗`，确认后禁用版本
        * 点击"删除"，弹出`删除版本确认弹窗`，确认后删除版本
    * 当当状态为禁用中时，展示"设为默认版本"、"启用"、"删除"
        * 点击"设为默认版本"，弹出`设为默认版本确认弹窗`，确认弹出危险色原生弹窗提示：禁用中的版本不支持设置为默认版本！
        * 点击"启用"，弹出`启用版本确认弹窗`，确认后启用版本
        * 点击"删除"，弹出`删除版本确认弹窗`，确认后删除版本

<!-- ### 3.4 操作菜单显示规则

`...`按钮下拉菜单在不同版本状态下的显示内容：

| 版本状态 | 是否默认 | 操作菜单选项 | 说明 |
|---------|---------|------------|------|
| 启用（0） | 是 | 禁用、删除 | 默认版本不可再设为默认 |
| 启用（0） | 否 | 设为默认、禁用、删除 | 非默认版本可设为默认 |
| 禁用（1） | 是 | 启用、删除 | 默认版本不可再设为默认 |
| 禁用（1） | 否 | 设为默认、启用、删除 | 非默认版本可设为默认 | -->

**注意：**
- 删除操作仅在没有进行中的运行任务时可执行
- 若删除的版本为默认版本，系统将自动切换默认版本至其他版本
- 若禁用的版本为默认版本，系统将自动切换默认版本至其他版本

---

## 4. 能力列表页

### 4.1 页面布局

* 发布和运行按钮展示：
    * 能力状态为"待发布"，展示"发布"按钮
    * 能力状态为"启用中"/"禁用中"，展示"运行"按钮

* 不同状态下`...`按钮的显示：
    * 能力状态为"待发布"，展示"详情"、"编辑"、"删除"
    * 能力状态为"禁用中"，展示"详情"、"编辑"、"启用"、"删除"
    * 能力状态为"启用中"，展示"详情"、"编辑"、"禁用"、"删除"

### 4.2 数据来源

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------|
| 能力列表-能力名称 | capability表 | capability_name | 获取 `capability.capability_name` |
| 能力列表-标签 | tag表 | tag_name | 通过 `tag.object_id=capability.id AND tag.tag_type=3` 关联查询 |
| 能力列表-状态 | capability表 | status | 获取后枚举转换 {0:"待发布",1:"启用中",2:"禁用中"} |
| 能力列表-默认版本 | capability_version表 | version_alias | 通过 `capability.default_version_id=capability_version.id` 获取 |
| 能力列表-创建人 | sys_user表 | real_name | 通过 `capability.created_by=sys_user.id` 获取 |
| 能力列表-创建时间 | capability表 | created_time | 获取后格式化为 yyyy-MM-dd |
| 操作按钮-编辑 | - | - | 根据状态显示：待发布/启用中/禁用中显示 |
| 操作按钮-删除 | - | - | 仅禁用中状态显示 |
| 操作按钮-运行 | - | - | 仅启用中状态显示 |
| 操作按钮-禁用 | - | - | 仅启用中状态显示 |

### 4.3 交互逻辑

* 点击Tab标签（全部/待发布/启用中/禁用中）
    * 切换列表数据，按 `capability.status` 筛选
    * 选中状态Tab高亮显示
* 鼠标悬浮在能力列表数据行时，数据行背景色变浅


* 点击`查看版本`按钮，跳转到`版本列表页`
    * 传递 `capability.id` 到版本列表页
    
* 点击列表中的`详情`，跳转到`能力详情页遮罩框`
    * 传递 `capability.id` 到详情遮罩框
* 点击`新建能力`按钮，跳转到`新建能力页`
    * 鼠标悬浮时按钮样式高亮

* 点击`运行`按钮
    * 若为“启用中”跳转至`运行能力页`
    * 若为“已禁用”弹出提示框“当前能力状态为禁用，不支持运行！如要支持运行，请先启用该能力。”
        * 点击`确定`后关闭弹框
        * 点击`启用并确定`后更新 `capability.status=1`，刷新列表
* 点击`发布`按钮
    * 校验能力状态为"待发布"，且有启用状态的版本，更新 `capability.status=1`，没有的话弹出`发布能力遮罩弹窗`
    * 更新成功后提示"发布成功"
    * 刷新列表
* 点击`编辑`按钮，跳转到`编辑能力页`
    * 传递 `capability.id` 到编辑页
    * `编辑能力页`标签内容需要附带上传递过来的标签信息
* 点击`禁用`按钮
    * 校验能力状态为"启用中"
    * 弹出`禁用能力确认弹窗`
    * 点击确定后更新 `capability.status=2`
    * 刷新列表
* 点击`删除`按钮
    * 校验能力状态为"禁用中"
    * 弹出`删除能力确认弹窗`
    * 点击确定后级联删除（更新 `capability.is_deleted=1`，关联删除版本和标签）
    * 刷新列表

---

## 5. 新建能力页

### 5.1 页面布局


### 5.2 数据来源

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------|
| 输入数据集类型下拉 | file_type表 | id, type_name | 获取启用的数据集类型，筛选 `is_deleted=0` |
| 输出数据集类型下拉 | file_type表 | id, type_name | 获取启用的数据集类型，筛选 `is_deleted=0` |
| 模板类型下拉 | tool表 | id, tool_name | 获取模板，筛选 `is_deleted=0`，根据template_type显示{0:"通用模板",1:"问答对模板"} |
| 已有标签 | tag表 | id, tag_name | 获取当前机构的标签，筛选 `tag_type=3` 且 `org_id` 为当前机构 |

### 5.3 交互逻辑
* 注意：可以有多个标签
* 点击面包屑`能力列表`，返回到`能力列表页`
* 输入`能力名称`
    * 必填项
    * 最大50字符
    * 校验同机构下名称唯一（查询 `capability.capability_name` 且 `capability.org_id=当前机构`）
* 选择`输入数据集类型`
    * 必填项
    * 下拉选项从 `file_type` 表获取，筛选 `is_deleted=0`
    * 保存时存储 `file_type.id`
* 鼠标悬浮在`输入数据集类型`标签旁的`问号`图标上
    * 展示文字提醒：能力运行时，需要给能力输入一个数据集，在该处需要定义能力支持的数据集类型，每一个能力只能有一个输入数据集类型。
* 选择`输出数据集类型`
    * 必填项
    * 下拉选项从 `file_type` 表获取，筛选 `is_deleted=0`
    * 保存时存储 `file_type.id`
* 鼠标悬浮在`输出数据集类型`标签旁的`问号`图标上
    * 展示文字提醒：能力运行后，会输出一个新的数据集，在该处需要定义能力支持的输出数据集类型，一个能力只能输出一个数据集类型。
* 选择`模板类型`
    * 可选项
    * 默认为无
    * 下拉选项从 `tool` 表获取，筛选 `is_deleted=0`
    * 保存时存储 `tool.id`
* 鼠标悬浮在`模板类型`标签旁的`问号`图标上
    * 展示文字提醒：如果需要在标注页面回显处理后的预识别结果，请选择模板进行关联；如果不需要，请选择无。

* 点击`添加标签`
    * 下方显示新建标签输入框
    * 输入标签名称后回车确认
    * 新建标签自动关联到当前机构，tag_type=3

* 鼠标悬浮在`添加标签`标签旁的`问号`图标上
    * 展示文字提醒：通过添加标签，可以对能力进行简单分类，在能力列表支持按照分类查询。

* 输入`简述`
    * 可选
    * 最大500字符
* 点击已有标签右上角`×`号
    * 取消该标签
* 鼠标悬浮在`重置`或`保存`按钮上，按钮样式高亮
* 点击`重置`按钮，清空所有操作
* 点击`保存`按钮
    * 校验必填项
    * 插入 `capability` 表
        * `status=0`（待发布）
        * `created_by` 为当前用户ID
        * `org_id` 为当前机构ID
    * 插入 `tag` 表（选中的标签）
        * `tag_type=3`（能力标签）
        * `object_id` 关联 `capability.id`
        * `org_id` 为当前机构ID
    * 返回到`能力列表页`，刷新列表

---

## 6. 编辑能力页

### 6.1 页面布局

与新建能力页相同，预填充现有数据

### 6.2 数据来源

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------|
| 能力名称 | capability表 | capability_name | 获取当前能力的 `capability_name` |
| 输入数据集类型 | capability表 + file_type表 | input_dataset_type, type_name | 获取 `input_dataset_type`（为file_type.id），关联查询 `file_type.type_name` |
| 输出数据集类型 | capability表 + file_type表 | output_dataset_type, type_name | 获取 `output_dataset_type`（为file_type.id），关联查询 `file_type.type_name` |
| 模板类型 | capability表 + tool表 | template_type, tool_name | 获取 `template_type`（为tool.id），关联查询 `tool.tool_name` |
| 能力描述 | capability表 | description | 获取当前能力的 `description` |
| 已有标签 | tag表 | id, tag_name | 获取当前能力关联的标签，筛选 `object_id=capability.id AND tag_type=3` |

### 6.3 交互逻辑

* 点击`重置`按钮，还原至初始状态（还原所有更改且未保存的操作）
* 点击`保存`按钮
    * 校验必填项
    * 更新 `capability` 表
    * 重新关联 `tag` 表（先删除原关联，再插入新关联）
    * 返回到`能力列表页`，刷新页面
* 其他交互逻辑与`新建能力页`相同

---

## 7. 能力详情页遮罩框

### 7.1 页面布局
* 在屏幕的右侧位置弹出遮罩框，宽度占屏幕的四分之一，展示能力详情
* 遮罩框包含能力详情页的所有信息，包括能力名称、输入数据集类型、输出数据集类型、模板类型、能力描述、标签、版本列表等

### 7.2 数据来源

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------||
| 能力名称 | capability表 | capability_name | 获取 `capability.capability_name` |
| 状态 | capability表 | status | 获取后枚举转换 {0:"待发布",1:"启用中",2:"禁用中"} |
| 默认版本 | capability_version表 | version_alias | 通过 `capability.default_version_id=capability_version.id` 获取 |
| 输入数据集类型 | capability表 + file_type表 | input_dataset_type, type_name | 通过 `capability.input_dataset_type=file_type.id` 获取 `file_type.type_name` |
| 输出数据集类型 | capability表 + file_type表 | output_dataset_type, type_name | 通过 `capability.output_dataset_type=file_type.id` 获取 `file_type.type_name` |
| 模板类型 | capability表 + tool表 | template_type, tool_name | 通过 `capability.template_type=tool.id` 获取 `tool.tool_name`，根据 `tool.template_type` 转换显示 |
| 创建人 | sys_user表 | real_name | 通过 `capability.created_by=sys_user.id` 获取 |
| 创建时间 | capability表 | created_time | 获取后格式化为 yyyy-MM-dd |
| 标签 | tag表 | tag_name | 通过 `tag.object_id=capability.id AND tag.tag_type=3` 获取 |
| 版本列表-版本号 | capability_version表 | version_no | 获取，筛选 `is_deleted=0` |
| 版本列表-版本别名 | capability_version表 | version_alias | 获取 |
| 版本列表-模型配置 | capability_version表 + model表 | model_config_type, model_name | 获取 `model_config_type` 枚举转换 {0:"镜像地址",1:"模型选择"}，当=1时关联 `model` 表获取 `model_name` |
| 版本列表-标签映射 | capability_version表 | label_mapping_type | 获取后枚举转换 {0:"不限制",1:"模板标签",2:"prompt"} |
| 版本列表-状态 | capability_version表 | version_status | 获取后枚举转换 {0:"启用",1:"禁用"} |
| 版本列表-是否默认 | capability_version表 | is_default | 获取后枚举转换 {0:"否",1:"是"} |
| 版本列表-操作按钮 | - | - | 查看始终显示；删除根据 `version_status=1` 时显示；禁用/启用根据状态显示 |
| 处理记录-运行ID | capability_run_log表 | run_id | 获取 |
| 处理记录-能力版本 | capability_run_log表 + capability_version表 | version_alias | 通过 `capability_run_log.version_id=capability_version.id` 获取 |
| 处理记录-输入数据集 | capability_run_log表 + dataset表 | dataset_name | 通过 `capability_run_log.input_dataset_id=dataset.id` 获取 |
| 处理记录-输出数据集 | capability_run_log表 + dataset表 | dataset_name | 通过 `capability_run_log.output_dataset_id=dataset.id` 获取 |
| 处理记录-进度 | capability_run_log表 | total_count, success_count, fail_count | 计算百分比：(success_count + fail_count) / total_count * 100% |
| 处理记录-操作 | - | - | 查看始终显示 |

### 7.3 交互逻辑

* 点击右上角的`×`号/点击左侧遮罩框外部返回`能力列表页`
* 悬浮至各问号图标上的显示文字同`编辑能力页`悬浮文字
* 详情页内容仅展示，不支持编辑
---

## 8. 发布能力遮罩弹窗

### 8.1 页面布局

### 8.2 交互逻辑

* 点击`确认`按钮，关闭遮罩窗口
* 点击`新建版本`按钮
    * 跳转至`新建版本页`
    * 传递 `capability.id`

---

## 9. 删除能力确认弹窗

### 9.1 页面布局

### 9.2 交互逻辑

* 点击`取消`按钮，关闭遮罩窗口
* 点击`确定`按钮
    * 更新 `capability.is_deleted=1`
    * 级联更新关联的 `capability_version.is_deleted=1`
    * 级联更新关联的 `tag.is_deleted=1`（筛选 `object_id=capability.id AND tag_type=3`）
    * 关闭遮罩窗口
    * 返回到能力列表页

---

## 10. 禁用能力确认弹窗

### 10.1 页面布局

### 10.2 交互逻辑

* 点击`取消`按钮，关闭遮罩窗口
* 点击`确定`按钮
    * 更新 `capability.status=2`（禁用中）
    * 关闭遮罩窗口
    * 刷新列表

---

## 11. 版本详情遮罩窗口

### 11.1 页面布局
* 展示该版本的信息

### 11.2 数据来源

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------||
| 版本号 | capability_version表 | version_no | 获取当前版本的 `version_no` |
| 版本别名 | capability_version表 | version_alias | 获取 `version_alias` |
| 版本状态 | capability_version表 | version_status | 获取后枚举转换 {0:"启用",1:"禁用"} |
| 配置方式 | capability_version表 | model_config_type | 获取后枚举转换 {0:"镜像地址",1:"模型选择"} |
| 模型 | capability_version表 + model表 | model_name | 当 `model_config_type=1` 时，通过 `capability_version.model_id=model.id` 获取 `model_name` |
| 镜像地址 | capability_version表 | docker_image | 当 `model_config_type=0` 时，获取 `docker_image` |
| 标签映射方式 | capability_version表 | label_mapping_type | 获取后枚举转换 {0:"不限制",1:"模板标签",2:"prompt"} |
| 是否需要GPU | capability_version表 | need_gpu | 获取后枚举转换 {0:"否",1:"是"} |
| CPU核数 | capability_version表 | cpu_cores | 获取 `cpu_cores`，可为空 |
| GPU显存 | capability_version表 | gpu_memory | 获取 `gpu_memory`，可为空，单位GB |
| 运行内存 | capability_version表 | ram_memory | 获取 `ram_memory`，可为空，单位GB |

### 11.3 交互逻辑

* 点击右上角`×`关闭按钮，关闭遮罩窗口

---

## 12. 新建版本页（编辑版本弹窗样式同新建版本页，不过需要展示已有数据）

### 12.1 页面布局

### 12.2 数据来源

### 12.3 交互逻辑

* 点击左上角`能力列表`返回`能力列表页`，点击`版本列表`返回`版本列表页`
* 版本号仅展示，不可修改
    * 版本输入框置灰
* 悬浮至版本号右侧问号图标
    * 展示提示文字：系统默认生成，无需修改
* 输入`版本别名`
    * 必填项
    * 最大50字符
    * 校验同能力下版本别名唯一（查询 `capability_version.capability_id=当前能力ID`）
* 点击`镜像地址`单选按钮
    * 显示`镜像地址`输入框，隐藏模型下拉框
* 点击`模型选择`单选按钮
    * 显示模型下拉框，隐藏镜像输入框
    * 下拉选项从 `model` 表获取启用状态的模型，筛选 `status=1` 且 `is_deleted=0`

### 12.3 参数设置（版本编辑/新建）

参数设置是版本配置的核心部分，用于定义能力运行时的输入参数。

#### 12.3.1 标签映射方式

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------|
| 标签映射方式 | capability_version表 | label_mapping_type | 获取后枚举转换 {0:"不映射",1:"模型标签",2:"prompt"} |

**交互逻辑：**
- 鼠标悬浮在`模型标签`旁的`?`图标
    - 展示提示文字：使用模板中配置的标签进行映射处理
- 鼠标悬浮在`prompt`旁的`?`图标
    - 展示提示文字：使用自定义prompt进行标签映射

#### 12.3.2 运行参数

运行参数用于定义能力运行时的动态输入参数，包括参数配置和参数值配置两部分。

##### 12.3.2.1 运行参数配置表（capability_version_param）

需要新增此表存储运行参数定义：

| 字段 | 英文名 | 类型 | 描述 |
| --- | --- | --- | --- |
| ID | id | String | ID |
| 能力版本ID | version_id | String | capability_version.id |
| 序号 | param_order | Integer | 参数顺序 |
| 中文名称 | zh_name | String | 参数中文名称 |
| 英文名称 | en_name | String | 参数英文名称（用于API传递） |
| 帮助提示 | help_tip | String | 参数说明 |
| 是否必填 | is_required | Integer | 是否必填 {0:"否",1:"是"} |
| 参数类型 | param_type | Integer | 参数类型 {0:"单选",1:"多选",2:"输入"} |
| 数据类型 | data_type | Integer | 数据类型 {0:"数字",1:"日期",2:"字符"} |
| 逻辑删除 | is_deleted | Integer | 逻辑删除 {0:"未删除",1:"已删除"} |

##### 12.3.2.2 运行参数值配置表（capability_version_param_value）

需要新增此表存储参数的选项值：

| 字段 | 英文名 | 类型 | 描述 |
| --- | --- | --- | --- |
| ID | id | String | ID |
| 运行参数ID | param_id | String | capability_version_param.id |
| 父级值ID | parent_value_id | String | 父级值ID，用于级联 |
| 选项值 | option_value | String | 选项的具体值 |
| 选项显示 | option_display | String | 选项的显示名称 |
| 是否默认值 | is_default | Integer | 是否默认项 {0:"否",1:"是"} |
| 序号 | value_order | Integer | 选项顺序 |
| 逻辑删除 | is_deleted | Integer | 逻辑删除 {0:"未删除",1:"已删除"} |

##### 12.3.2.3 页面数据来源

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------|
| 运行参数列表 | capability_version_param表 | id, param_order, zh_name, en_name, help_tip, is_required, param_type, data_type | 获取，筛选 `version_id=当前版本ID` 且 `is_deleted=0`，按 `param_order` 排序 |
| 运行参数-选项值 | capability_version_param_value表 | option_value, option_display, is_default, value_order | 获取，筛选 `param_id=当前参数ID` 且 `is_deleted=0`，按 `value_order` 排序 |

##### 12.3.2.4 运行参数表格交互

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ 序号  │ 中文名称  │ 英文名称  │ 帮助提示  │ 必填  │ 类型     │ 数据类型 │ 操作 │
│ 1     │ 标签     │ CLASSES  │          │ ✓ 必填 │ [单选▼]  │ [数字▼]  │新增  │
│ 1_1   │ 数字     │          │          │        │          │          │ 删除 │
│ 2     │ 日期     │ DATE     │          │ ✓ 必填 │ [多选▼]  │ [日期▼] │新增  │
│ 2_1   │ 日期选择 │          │          │        │          │          │ 删除 │
│ 3     │ 描述     │ DESC     │          │ ✓ 必填 │ [输入▼]  │ [字符▼] │新增  │
└─────────────────────────────────────────────────────────────────────────────┘
```

**交互逻辑：**
- 鼠标悬浮在`运行参数`旁的`?`图标
    - 展示提示文字：运行时需要填写的参数，可根据实际情况进行配置
- 表格左侧序号支持展开/折叠（显示∨符号表示可折叠）
- 点击`新增`按钮
    - 在当前行下方新增一行空白参数记录
    - 自动生成序号（基于当前最大序号+1）
- 点击`删除`按钮
    - 删除当前行参数记录
    - 若有子选项，同时删除关联的 `capability_version_param_value` 记录
- 参数类型下拉选项：`单选`、`多选`、`输入`
- 数据类型下拉选项：`数字`、`日期`、`字符`
- 勾选`必填`复选框，设置 `is_required=1`

**子项配置逻辑：**
- 当`数据类型`选择`数字`时，自动显示子项行，需要输入默认值
- 当`数据类型`选择`日期`时，自动显示子项行，显示单选按钮（选择日期）和日期输入框
- 当`数据类型`选择`字符`时，无子项

**参数保存逻辑：**
- 点击`创建/保存`按钮时
    - 插入/更新 `capability_version_param` 表
    - 插入/更新 `capability_version_param_value` 表（参数类型为`单选`/`多选`时）


* 点击`是否需要GPU`单选按钮
    * 悬浮至需要旁问号图标：
        * 展示提示内容：当需要使用到GPU时，请选择该项。
    * 不需要至不需要旁问号图标：
        * 展示提示内容：当不需要使用到GPU时，请选择该项。
* 资源要求（要求内容不能为空或为0，或为负数）
    * 悬浮问号图标：
        * 展示提示内容：填写当前版本满足运行时的最小资源要求
    
    * 输入`CPU核数`
        * 正整数
        * 步进器：增量按钮一次增1，减量按钮一次减1
    * 输入`GPU显存`（在选中`需要GPU`时显示）
        * 小数（精准到0.1）
        * 步进器：增量按钮一次增0.1，减量按钮一次减0.1
    * 输入`运行内存`
        * 小数（精准到0.1）
        * 步进器：增量按钮一次增0.1，减量按钮一次减0.1
* 鼠标悬浮在`创建`或`重置`按钮上，按钮样式高亮
* 点击`重置`按钮 
    * 撤销当前所有参数配置（含输入、选择、设置项），恢复为上次保存的初始状态
* 点击`创建`按钮
    * 校验必填项
    * 插入 `capability_version` 表
        * `capability_id` 为当前能力ID
        * `version_status=0`（启用）
        * `version_no` 自动生成（格式：v{序号}，如v1.0, v1.1）
        * `created_by` 为当前用户ID
        * `org_id` 为当前机构ID
        * 根据 `model_config_type` 存储镜像地址或模型ID
    * 若是第一个版本，自动设置 `is_default=1`，同时更新 `capability.default_version_id`
    * 关闭遮罩窗口，返回`版本列表页`
    * 刷新版本列表

---

## 13. 删除版本确认弹窗

### 13.1 页面布局

### 13.2 交互逻辑

* 点击`取消`按钮，关闭遮罩窗口
* 点击`确定`按钮
    * 更新 `capability_version.is_deleted=1`
    * 若删除的是默认版本，同时更新 `capability.default_version_id` 为其他版本
    * 关闭遮罩窗口
    * 刷新版本列表

---

## 14. 设为默认版本确认弹窗

### 14.1 页面布局

### 14.2 交互逻辑

* 点击`取消`按钮，关闭遮罩窗口
* 点击`确定`按钮
    * 更新 `capability_version.is_default=1`（当前版本）
    * 更新同能力下其他版本的 `is_default=0`
    * 更新 `capability.default_version_id` 为当前版本ID
    * 关闭遮罩窗口
    * 刷新版本列表

---

## 15. 禁用版本确认弹窗

### 15.1 页面布局

### 15.2 交互逻辑

* 点击`取消`按钮，关闭遮罩窗口
* 点击`确定`按钮
    * 更新 `capability_version.version_status=1`（禁用）
    * 若禁用的是默认版本，需要提示"该版本为默认版本，禁用后将自动切换默认版本"，然后更新默认版本
    * 关闭遮罩窗口
    * 刷新版本列表

---

## 16. 启用版本确认弹窗

### 16.1 页面布局


### 16.2 交互逻辑

* 点击`取消`按钮，关闭遮罩窗口
* 点击`确定`按钮
    * 更新 `capability_version.version_status=0`（启用）
    * 关闭遮罩窗口
    * 刷新版本列表

---

## 17. 运行能力页

### 17.1 页面布局

* 名称：由`能力列表页`传递过来，输入框置灰，不可编辑

### 17.2 数据来源

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------||
| 能力名称 | capability表 | capability_name | 获取当前能力的 `capability_name` |
| 版本选择下拉 | capability_version表 | id, version_alias | 获取启用状态的版本，筛选 `capability_id=当前能力ID` 且 `version_status=0` 且 `is_deleted=0` |
| 当前默认版本 | capability表 + capability_version表 | version_alias | 通过 `capability.default_version_id=capability_version.id` 获取 |
| 输入数据集下拉 | dataset表 | id, dataset_name | 获取原文件类型数据集，筛选 `dataset_file_type=0` 且 `is_deleted=0` 且 `org_id=当前机构ID` |

### 17.3 交互逻辑

* 点击左上角`能力列表`面包屑，可返回`能力列表页`
* 选择`版本`
    * 必填项
    * 下拉选项仅显示启用状态的版本
* `输入数据集`
    * 必填项
    * 点击`选择`
        * 弹出`选择数据集遮罩弹窗`
            * 从 `dataset` 表获取原文件类型数据集
                * 筛选 `dataset_file_type=0`（原文件类型）
                * 筛选状态排除：上传中、处理中、入库中、处理失败、入库失败
                * 筛选 `org_id=当前机构ID`
                * 筛选 `is_deleted=0`
            * 确定之后关闭弹窗，返回`运行能力页`，返回所勾选内容的ID和名称信息
* 输入`输出数据集名称`
    * 必填项
    * 可修改
    * 默认值（在选择`输入数据集`后自动生成）：原数据集名称 + "_预识别"
* 鼠标悬浮在`运行`按钮上，按钮样式高亮

* 点击`运行`按钮
    * 校验必填项
    * 校验排队任务不超过2个（查询 `capability_run_log` 表，筛选 `capability_id=当前能力ID` 且 `progress_status=0`）
    * 插入 `dataset` 表（输出数据集）
        * `dataset_name` 为输入的输出数据集名称
        * `dataset_file_type=2`（预处理类型）
        * `file_type_id` 为能力的输出数据集类型ID
        * `org_id` 为当前机构ID
        * `created_by` 为当前用户ID
    * 插入 `capability_run_log` 表
        * `run_id` 自动生成
        * `capability_id` 为当前能力ID
        * `version_id` 为选择的版本ID
        * `input_dataset_id` 为选择的输入数据集ID
        * `output_dataset_id` 为新建的输出数据集ID
        * `total_count` 从输入数据集获取
        * `progress_status=0`（排队中）
        * `org_id` 为当前机构ID
        * `created_by` 为当前用户ID
    <!-- * 触发异步任务执行 -->
    * 弹出提示：运行任务已创建
    * 返回`能力列表页`，并刷新列表页数据

### 17.4 选择数据集遮罩弹窗

#### 17.4.1 页面布局

* 弹窗主体：居中显示，宽度占屏幕四分之三（max-w-6xl），最大高度90vh
* 弹窗头部：标题"选择数据集"，右侧关闭按钮
<!-- * 提示条：蓝色背景提示，数据集状态为上传中、处理中、入库中、处理失败、入库失败的数据集无法进行选择
* 搜索与操作栏：数据集名称搜索框、排序下拉、新建按钮
* 数据集卡片网格：以卡片形式展示数据集列表，每行4列
* 底部：左侧分页控件，右侧确认按钮 -->

#### 17.4.2 数据来源

| 页面元素 | 数据来源 | 字段说明 | 获取方式 |
|---------|---------|---------|---------|
| 数据集卡片-封面图 | dataset表 + file_mapping表 | file_url | 通过 `dataset.cover_file_id=file_mapping.id` 获取，若为空显示默认图 |
| 数据集卡片-ID | dataset表 | id | 获取 |
| 数据集卡片-名称 | dataset表 | dataset_name | 获取 |
| 数据集卡片-创建人 | dataset表 + sys_user表 | real_name | 通过 `dataset.created_by=sys_user.id` 获取 |
| 数据集卡片-文件数量 | dataset表 | file_count | 获取 |
| 数据集卡片-文件大小 | dataset表 | file_size | 获取，单位KB/MB |
| 数据集卡片-创建时间 | dataset表 | created_time | 获取后计算相对时间（如"2天前"） |
| 数据集列表 | dataset表 | - | 获取，筛选条件见下方 |

**数据集列表筛选条件：**

| 筛选项 | 字段 | 值 | 说明 |
|-------|------|-----|------|
| 数据集文件类型 | dataset_file_type | 0 | 原文件类型 |
| 机构ID | org_id | 当前机构ID | 当前用户所属机构 |
| 逻辑删除 | is_deleted | 0 | 未删除 |
| 状态排除 | - | 上传中、处理中、入库中、处理失败、入库失败 | 排除不可选数据集 |

#### 17.4.3 交互逻辑

* 在弹窗中搜索数据集名称
    * 输入框实时搜索
    * 按 `dataset.dataset_name` 模糊筛选
* 选择排序方式
    * 创建日期（倒序）：按 `created_time` 降序排列（默认）
    * 创建日期（正序）：按 `created_time` 升序排列
* 点击数据集卡片上的单选按钮
    * 选中该数据集（单选模式）
    * 已选中的卡片边框变为蓝色
* 点击`取消`按钮
    * 关闭遮罩弹窗
    * 不返回任何数据
    * 保持`运行能力页`原状态
* 点击`确认`按钮
    * 关闭弹窗
    * 返回所选数据集的 `id` 和 `dataset_name` 到`运行能力页`
    * `运行能力页`的`输入数据集`输入框自动填入数据集名称
    * `输出数据集名称`输入框自动填入默认值：`{输入数据集名称}_预处理`
* 点击右上角`×`关闭按钮
    * 关闭遮罩弹窗
    * 不返回任何数据

#### 17.4.4 页面分页

* 默认显示第1页
* 每页显示数量：12条（根据卡片网格布局）
* 分页控件：上一页、页码、下一页
* 点击页码切换对应页数据

---

## 18. 状态枚举

| 对象 | 状态值 | 说明 |
|------|-------|------|
| 能力（capability.status） | 0 | 待发布 |
| 能力（capability.status） | 1 | 启用中 |
| 能力（capability.status） | 2 | 禁用中 |
| 版本（capability_version.version_status） | 0 | 启用 |
| 版本（capability_version.version_status） | 1 | 禁用 |
| 模型配置方式（capability_version.model_config_type） | 0 | 镜像地址 |
| 模型配置方式（capability_version.model_config_type） | 1 | 模型选择 |
| 标签映射方式（capability_version.label_mapping_type） | 0 | 不限制 |
| 标签映射方式（capability_version.label_mapping_type） | 1 | 模板标签 |
| 标签映射方式（capability_version.label_mapping_type） | 2 | prompt |
| 数据集文件类型（dataset.dataset_file_type） | 0 | 原文件 |
| 数据集文件类型（dataset.dataset_file_type） | 1 | 结果文件 |
| 数据集文件类型（dataset.dataset_file_type） | 2 | 预处理 |
| 模板类型（tool.template_type） | 0 | 通用模板 |
| 模板类型（tool.template_type） | 1 | 问答对模板 |
| 运行进度（capability_run_log.progress_status） | 0 | 排队中 |
| 运行进度（capability_run_log.progress_status） | 1 | 执行中 |
| 运行进度（capability_run_log.progress_status） | 2 | 处理完成 |
| 运行进度（capability_run_log.progress_status） | 3 | 已终止 |
| 运行进度（capability_run_log.progress_status） | 4 | 处理失败 |
| 标签类型（tag.tag_type） | 0 | 数据集标签 |
| 标签类型（tag.tag_type） | 1 | 单元标签 |
| 标签类型（tag.tag_type） | 2 | 用户标签 |
| 标签类型（tag.tag_type） | 3 | 能力标签 |

---

## 19. 限制规则

| 规则 | 说明 |
|------|------|
| 删除能力限制 | 仅"禁用中"状态可删除，删除时级联删除版本和标签 |
| 删除版本限制 | 禁止删除正在运行的版本（无进行中的 `progress_status=0或1` 记录） |
| 禁用版本限制 | 若版本为默认版本，禁用后需切换默认版本 |
| 发布限制 | 需先有启用状态的版本才可发布能力 |
| 版本默认限制 | 第一个版本自动设为默认版本 |
| 运行限制 | 排队任务超过2个时不允许新增运行 |
| 名称唯一性 | 同机构下能力名称不可重复，同能力下版本别名不可重复 |

---

## 20. 名称唯一性规则

| 对象 | 唯一性范围 | 说明 |
|------|-----------|------|
| 能力名称 | 同机构（org_id） | 同一机构下能力名称不可重复 |
| 版本别名 | 同能力（capability_id） | 同一能力下版本别名不可重复 |

---
<!-- 
## 20. 操作按钮显示规则

### 20.1能力列表页

| 能力状态 | 操作按钮 |
|---------|---------|
| 待发布（0） | 编辑、删除 |
| 启用中（1） | 运行、编辑、禁用 |
| 禁用中（2） | 编辑、删除 |

### 20.2 能力详情页

| 能力状态 | 操作按钮 |
|---------|---------|
| 待发布（0） | 编辑、发布、删除 |
| 启用中（1） | 编辑、发布、禁用、删除 |
| 禁用中（2） | 编辑、发布、禁用、删除 |

### 20.3 版本列表

| 版本状态 | 是否默认 | 操作按钮 |
|---------|---------|---------|
| 启用（0） | 是 | 查看、删除、禁用 |
| 启用（0） | 否 | 查看、删除、设为默认、禁用 |
| 禁用（1） | 是 | 查看、删除、启用 |
| 禁用（1） | 否 | 查看、删除、设为默认、启用 |

---

**文档信息**
- 创建时间：2026-04-22
- 更新时间：2026-04-22
- 来源：曲尺数据标注平台需求规格说明书、原型图（my-picture/）、实体设计文档（annotation-platform-backend/实体/pipeline/requirement.md） -->

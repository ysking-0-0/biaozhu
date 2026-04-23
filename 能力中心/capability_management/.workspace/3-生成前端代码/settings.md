## 配置
| 配置项              | 配置值                                               |
| ------------------- | ---------------------------------------------------- |
| base package        | `com.bytefactory.annotation.platform.backend_layout` |
| API prefix          | `api-backend_layout`                                 |
| Database            | `H2 Database with MySQL dialect`                     |
| context path        | `/`                                                  |
| vite resolve alias  | `@backend_layout`                                    |
| vite base           | "./"                                                 |
| vue Language        | `javascript`                                         |
| Axios baseURL       | window.g.BASE_URL                                    |
| vue router mode     | `hash`                                               |
| vue                 | `vue3`                                               |
| state               | `pinia`                                              |
| ui                  | `element-plus`                                       |
| i18n                | `vue-i18n`                                           |
| default_language    | `zh-CN`                                              |
| supported_languages | `zh-CN, en-US`                                       |

### request.js内容
* 请求对象变量`request`
* 请求头： Authorization: Bearer <token>。
* 响应拦截器：
    成功时直接返回 response.data。
    失败时根据 error.response.status 打印错误信息：
    401 → "未授权，请重新登录"
    403 → "禁止访问"
    404 → "请求的资源不存在"
    500 → "服务器错误"
    其他 → "请求失败"
    最后统一 Promise.reject(error)。
* 优先导出全局对象,无则导出自定义对象 `export default window.global_func_request || request`

### 路由配置规范

**重要：所有业务路由必须放在 `/admin` 下**

```js
{
  path: '/admin',
  component: () => import('@xxx/xxx/xxx.vue'),
  redirect: '/admin/xxx',
  children: [
    // 业务路由放在这里
  ]
}
```

| 字段         | 类型    | 必填 | 说明                                          |
| ------------ | ------- | ---- | --------------------------------------------- |
| name         | String  | 是   | 路由名称，用于命名跳转                        |
| title        | String  | 是   | i18n key，必须使用英文前缀（如 `route.home`） |
| permission   | String  | 是   | 权限代码                                      |
| icon         | String  | 否   | 内联 SVG 图标                                 |
| order        | Number  | 否   | 菜单排序                                      |
| requiresAuth | Boolean | 是   | 是否需要登录                                  |
| hidden       | Boolean | 否   | 是否隐藏（不显示在侧边栏）                    |

---

**一、目录（父级分组，无组件）**

用于将相关菜单分组，不对应具体页面：

```js
{
  path: 'xxx',           // 目录路径，相对 /admin
  meta: {
    title: 'xxx',
    permission: 'xxx',
    icon: '<svg>...</svg>',
    order: 1,
    requiresAuth: true
  },
  children: [
    // 子菜单放这里
  ]
}
```

**注意事项：**
- `title` 必须使用 **英文 i18n key**（如 `route.home`），禁止使用中文（如 `首页`）
- 语言包中对应 key 示例：
```json
  // zh-CN.json
  "route": {
    "home": "首页",
    "userManagement": "人员管理"
  }
  // en-US.json
  "route": {
    "home": "Home",
    "userManagement": "User Management"
  }
```

用于新建、编辑、详情等页面，通过 `meta.hidden: true` 隐藏：

---

### 路由跳转规范

**必须使用路由名称进行跳转，禁止使用路径跳转**

```js
// ✅ 正确：使用路由名称
router.push({ name: 'OrderCreate' })
router.push({ name: 'OrderEdit', params: { id: 123 } })
router.push({ name: 'OrderList', query: { status: 'pending' } })

// ❌ 错误：使用路径
router.push('/admin/orderList/create')
router.push(`/admin/orderList/edit/${id}`)
```

**规范要求:**
- 子路由使用**相对路径**（如 `orderList`），自动拼接为 `/admin/orderList`
- 图标使用内联 SVG 字符串

### i18n 国际化规范
**语言包格式:** JSON（非 JS）

**模块语言包位置:**
```
modules/{模块名}/src/i18n/locales/zh-CN.json
modules/{模块名}/src/i18n/locales/en-US.json
```

### 权限规范
**权限指令使用:**

```vue
<!-- 菜单权限：在路由 meta 中配置 -->
<!-- 按钮权限：在模板中使用 -->
<el-button v-permission="['permissionCode']">按钮</el-button>
```

**权限代码规范:**
- 菜单权限：路由 `meta.permission`
- 按钮权限：`v-permission="['code']`

### 分页组件配置
- 统一位于列表页右下角
- 对于整页，默认展示10条
- 对于弹窗，默认展示5条
| 共[x] 条 | 共[x]页 | 上一页 | 首页 | 1 2 3 ... | 尾页 | 下一页 | 跳转第[输入框]页 确定 | 每页[输入框]条 确定 |
- 输入跳转时，输入小于最小页跳转至首页，输入大于最大页跳转至尾页
- **必须使用 i18n**：所有文本需通过 `$t()` 国际化

**i18n key（需在模块语言包中定义）**：
```json
"common": {
  "total": "共 {total} 条",
  "totalPages": "共 {pages} 页",
  "prevPage": "上一页",
  "nextPage": "下一页",
  "firstPage": "首页",
  "lastPage": "尾页",
  "jumpTo": "跳转到",
  "page": "页",
  "confirm": "确定",
  "pageSize": "每页",
  "pageSizeUnit": "条"
}
```

**英文对应**：
```json
"common": {
  "total": "Total {total} items",
  "totalPages": "{pages} pages",
  "prevPage": "Previous",
  "nextPage": "Next",
  "firstPage": "First",
  "lastPage": "Last",
  "jumpTo": "Go to",
  "page": "page",
  "confirm": "Go",
  "pageSize": "Show",
  "pageSizeUnit": "items"
}
```
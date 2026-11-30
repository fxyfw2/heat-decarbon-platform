import 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    public?: boolean
    permission?: string
    /** 所属导航模块，对应 MODULE_META.key；403/404 无此字段。 */
    module?: string
    /** 同一模块内的导航顺序。 */
    navOrder?: number
  }
}

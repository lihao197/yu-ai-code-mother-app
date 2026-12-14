import type { GenerateServiceProps } from '@umijs/openapi'

// 根据后端接口生成 前端请求 和 TS 数据模型代码
const config: GenerateServiceProps = {
  requestLibPath: "import request from '@/request'",
  schemaPath: 'http://localhost:8124/api/v3/api-docs',
  serversPath: './src',
  hook: {
    customType: (schemaObject, namespace, originGetType) => {
      // 后端通过 Jackson 将 Long/long 序列化为字符串，前端也必须保持 string
      if (schemaObject?.type === 'integer' && schemaObject.format === 'int64') {
        return 'string'
      }
      return originGetType(schemaObject, namespace)
    },
  },
}

export default config

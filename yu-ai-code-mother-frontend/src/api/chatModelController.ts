// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** 此处后端没有提供注释 GET /model */
export async function model(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.modelParams,
  options?: { [key: string]: any }
) {
  return request<string>('/model', {
    method: 'GET',
    params: {
      // message has a default value: Hello
      message: 'Hello',
      ...params,
    },
    ...(options || {}),
  })
}

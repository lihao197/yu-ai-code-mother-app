/* eslint-disable @typescript-eslint/no-explicit-any */

declare namespace API {
  type AppAddRequest = {
    initPrompt?: string
  }

  type AppAdminUpdateRequest = {
    id?: string
    appName?: string
    cover?: string
    priority?: number
    tags?: string[]
  }

  type AppDeployRequest = {
    appId?: string
  }

  type AppQueryRequest = {
    pageNum?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    id?: string
    appName?: string
    cover?: string
    initPrompt?: string
    codeGenType?: string
    deployKey?: string
    priority?: number
    userId?: string
    tag?: string
  }

  type AppUpdateRequest = {
    id?: string
    appName?: string
    tags?: string[]
  }

  type AppVersionCompareRequest = {
    appId?: string
    version1?: number
    version2?: number
  }

  type AppVersionRollbackRequest = {
    appId?: string
    currentVersion?: number
    rollbackVersion?: number
  }

  type AppVersionCompareVO = {
    appId?: string
    version1?: string
    version2?: string
    content1?: string
    content2?: string
  }

  type AppVersionRollbackVO = {
    appId?: string
    currentVersion?: number
    rollbackVersion?: number
    rollbackVersionContent?: string
  }

  type AppVO = {
    id?: string
    appName?: string
    cover?: string
    initPrompt?: string
    codeGenType?: string
    deployKey?: string
    deployedTime?: string
    priority?: number
    userId?: string
    createTime?: string
    updateTime?: string
    latestVersion?: number
    currentVersion?: number
    tags?: string[] | string
    user?: UserVO
  }

  type BaseResponseAppVO = {
    data?: AppVO
    code?: number
    message?: string
  }

  type BaseResponseAppVersionCompareVO = {
    data?: AppVersionCompareVO
    code?: number
    message?: string
  }

  type BaseResponseAppVersionRollbackVO = {
    data?: AppVersionRollbackVO
    code?: number
    message?: string
  }

  type BaseResponseBoolean = {
    data?: boolean
    code?: number
    message?: string
  }

  type BaseResponseLoginUserVO = {
    data?: LoginUserVO
    code?: number
    message?: string
  }

  type BaseResponseLong = {
    data?: string
    code?: number
    message?: string
  }

  type BaseResponseStringList = {
    data?: string[]
    code?: number
    message?: string
  }

  type BaseResponseObject = {
    data?: Record<string, any>
    code?: number
    message?: string
  }

  type BaseResponsePageAppVO = {
    data?: PageAppVO
    code?: number
    message?: string
  }

  type BaseResponsePageUserVO = {
    data?: PageUserVO
    code?: number
    message?: string
  }

  type DeleteRequest = {
    id?: string
  }

  type getAppVOByIdByAdminParams = {
    id: string
  }

  type getAppVOByIdParams = {
    id: string
  }

  type LoginUserVO = {
    id?: string
    userAccount?: string
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
    createTime?: string
    updateTime?: string
  }

  type PageAppVO = {
    records?: AppVO[]
    pageNumber?: string
    pageSize?: string
    totalPage?: string
    totalRow?: string
    optimizeCountQuery?: boolean
  }

  type PageUserVO = {
    records?: UserVO[]
    pageNumber?: string
    pageSize?: string
    totalPage?: string
    totalRow?: string
    optimizeCountQuery?: boolean
  }

  type UserAddRequest = {
    userName?: string
    userAccount?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
  }

  type UserLoginRequest = {
    userAccount?: string
    userPassword?: string
  }

  type UserQueryRequest = {
    pageNum?: number
    pageSize?: number
    sortField?: string
    sortOrder?: string
    id?: string
    userName?: string
    userAccount?: string
    userProfile?: string
    userRole?: string
  }

  type UserRegisterRequest = {
    userAccount?: string
    userPassword?: string
    checkPassword?: string
    userName?: string
  }

  type UserUpdateRequest = {
    id?: string
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
  }

  type UserVO = {
    id?: string
    userAccount?: string
    userName?: string
    userAvatar?: string
    userProfile?: string
    userRole?: string
    createTime?: string
  }
}

/**
 * Mock 数据层 — 提供所有接口的假数据
 * 后续切换真实后端只需替换各 api/*.js 中的调用
 */

// ========== 模拟数据 ==========

const mockUser = {
  id: 1,
  username: '2023001',
  password: '123456',
  realName: '张三',
  phone: '13800138001',
  avatar: '',
  createTime: '2025-09-01 10:00:00'
}

const mockUsers = [
  mockUser,
  { id: 2, username: '2023002', password: '123456', realName: '李四', phone: '13800138002', avatar: '', createTime: '2025-09-05 14:00:00' },
  { id: 3, username: '2023003', password: '123456', realName: '王五', phone: '13800138003', avatar: '', createTime: '2025-10-10 09:00:00' }
]

const goodsTypes = [
  { id: 1, typeName: '手机数码', sort: 1 },
  { id: 2, typeName: '证件卡类', sort: 2 },
  { id: 3, typeName: '书籍文具', sort: 3 },
  { id: 4, typeName: '衣物箱包', sort: 4 },
  { id: 5, typeName: '水杯饰品', sort: 5 },
  { id: 6, typeName: '其他物品', sort: 6 }
]

const mockLostList = [
  { id: 1, userId: 1, userName: '张三', typeId: 1, typeName: '手机数码', goodsName: 'iPhone 15 蓝色', lostAddress: '图书馆三楼自习区', lostTime: '2025-12-01 14:30', goodsDesc: '蓝色iPhone 15，手机壳是透明的，屏保是一只猫。里面有重要学习资料，希望能找回，谢谢！', goodsImg: '', status: 1, statusText: '审核通过', createTime: '2025-12-01 15:00' },
  { id: 2, userId: 2, userName: '李四', typeId: 2, typeName: '证件卡类', goodsName: '校园一卡通', lostAddress: '第一食堂', lostTime: '2025-12-02 12:10', goodsDesc: '在食堂吃饭时忘记拿走的校园卡，学号2023002，背面贴了绿色贴纸', goodsImg: '', status: 3, statusText: '已认领完成', createTime: '2025-12-02 12:30' },
  { id: 3, userId: 3, userName: '王五', typeId: 3, typeName: '书籍文具', goodsName: '高等数学（上）课本', lostAddress: '教学楼A栋301教室', lostTime: '2025-11-28 16:00', goodsDesc: '同济版高数上册，封面有"王五"名字，里面有很多笔记', goodsImg: '', status: 1, statusText: '审核通过', createTime: '2025-11-28 16:20' },
  { id: 4, userId: 1, userName: '张三', typeId: 5, typeName: '水杯饰品', goodsName: '白色保温杯', lostAddress: '操场看台', lostTime: '2025-12-03 18:00', goodsDesc: '白色膳魔师保温杯，杯身贴了一张动漫贴纸', goodsImg: '', status: 0, statusText: '待审核', createTime: '2025-12-03 18:30' },
  { id: 5, userId: 2, userName: '李四', typeId: 4, typeName: '衣物箱包', goodsName: '灰色连帽卫衣', lostAddress: '第二食堂', lostTime: '2025-12-04 11:40', goodsDesc: '灰色卫衣，胸口有NIKE标志，L码', goodsImg: '', status: 1, statusText: '审核通过', createTime: '2025-12-04 12:00' },
  { id: 6, userId: 3, userName: '王五', typeId: 1, typeName: '手机数码', goodsName: '小米充电宝20000mAh', lostAddress: '图书馆二楼', lostTime: '2025-12-05 20:00', goodsDesc: '白色小米充电宝，有黑色数据线绑在一起', goodsImg: '', status: 1, statusText: '审核通过', createTime: '2025-12-05 20:15' },
  { id: 7, userId: 1, userName: '张三', typeId: 2, typeName: '证件卡类', goodsName: '身份证', lostAddress: '校门口', lostTime: '2025-12-06 08:30', goodsDesc: '丢失身份证，地址是广州市天河区，急需找回', goodsImg: '', status: 0, statusText: '待审核', createTime: '2025-12-06 08:45' },
  { id: 8, userId: 2, userName: '李四', typeId: 6, typeName: '其他物品', goodsName: '蓝色雨伞', lostAddress: '教学楼B栋走廊', lostTime: '2025-12-07 17:00', goodsDesc: '蓝色长柄雨伞，手柄是弯钩的', goodsImg: '', status: 2, statusText: '审核驳回', createTime: '2025-12-07 17:10' }
]

const mockFindList = [
  { id: 1, userId: 3, userName: '王五', typeId: 1, typeName: '手机数码', goodsName: '白色蓝牙耳机', findAddress: '图书馆三楼', findTime: '2025-12-01 16:00', goodsDesc: '捡到一副白色蓝牙耳机，像AirPods，在图书馆三楼靠窗位置', goodsImg: '', status: 1, statusText: '审核通过', createTime: '2025-12-01 16:20' },
  { id: 2, userId: 1, userName: '张三', typeId: 2, typeName: '证件卡类', goodsName: '学生证', findAddress: '教学楼B栋', findTime: '2025-12-02 10:30', goodsDesc: '在B栋203教室捡到一个学生证，学号2023005，请失主联系我', goodsImg: '', status: 1, statusText: '审核通过', createTime: '2025-12-02 10:45' },
  { id: 3, userId: 2, userName: '李四', typeId: 4, typeName: '衣物箱包', goodsName: '黑色双肩书包', findAddress: '操场', findTime: '2025-12-03 15:00', goodsDesc: '在操场篮球架下捡到一个黑色双肩包，里面有笔记本和水杯', goodsImg: '', status: 3, statusText: '已认领完成', createTime: '2025-12-03 15:20' },
  { id: 4, userId: 3, userName: '王五', typeId: 6, typeName: '其他物品', goodsName: '折叠雨伞', findAddress: '第一食堂', findTime: '2025-12-04 12:00', goodsDesc: '在第一食堂餐桌上捡到一把蓝色折叠雨伞', goodsImg: '', status: 0, statusText: '待审核', createTime: '2025-12-04 12:15' },
  { id: 5, userId: 1, userName: '张三', typeId: 3, typeName: '书籍文具', goodsName: '英语四级真题', findAddress: '图书馆五楼', findTime: '2025-12-05 19:00', goodsDesc: '2025年12月四级真题卷，上面写了一个名字叫刘芳', goodsImg: '', status: 1, statusText: '审核通过', createTime: '2025-12-05 19:10' },
  { id: 6, userId: 2, userName: '李四', typeId: 5, typeName: '水杯饰品', goodsName: '粉色保温杯', findAddress: '第二食堂', findTime: '2025-12-06 08:00', goodsDesc: '粉色保温杯，杯盖上有一个小熊挂件', goodsImg: '', status: 1, statusText: '审核通过', createTime: '2025-12-06 08:15' }
]

const mockMessages = [
  { id: 1, publishType: 1, publishId: 1, fromUserId: 3, fromUserName: '王五', content: '同学你好，我在图书馆好像看到过这个手机，是放在充电口那边吗？', createTime: '2025-12-01 16:30' },
  { id: 2, publishType: 1, publishId: 1, fromUserId: 1, fromUserName: '张三', content: '是的！就是放在充电口那边的台子上', createTime: '2025-12-01 17:00' },
  { id: 3, publishType: 1, publishId: 1, fromUserId: 3, fromUserName: '王五', content: '那可能已经被交到图书馆管理员那里了，你去问问看', createTime: '2025-12-01 17:10' },
  { id: 4, publishType: 2, publishId: 1, fromUserId: 1, fromUserName: '张三', content: '耳机还在吗？我昨天也在图书馆丢了一副白色耳机', createTime: '2025-12-02 09:00' }
]

const mockClaims = [
  { id: 1, publishType: 2, publishId: 2, applyUserId: 2, applyUserName: '李四', applyDesc: '这个学生证应该是我的，我的学号是2023002，名字是李四', checkStatus: 1, checkStatusText: '已通过', createTime: '2025-12-02 14:00' },
  { id: 2, publishType: 1, publishId: 2, applyUserId: 3, applyUserName: '王五', applyDesc: '这张一卡通是我昨天在食堂丢失的，背面有我贴的绿色贴纸', checkStatus: 1, checkStatusText: '已通过', createTime: '2025-12-03 10:00' },
  { id: 3, publishType: 2, publishId: 3, applyUserId: 1, applyUserName: '张三', applyDesc: '这个黑色书包是我的，里面有一本笔记本和红色水杯', checkStatus: 1, checkStatusText: '已通过', createTime: '2025-12-04 09:00' }
]

// ========== Mock 延迟工具 ==========
const delay = (ms = 300) => new Promise(resolve => setTimeout(resolve, ms))

// ========== 学生用户 API ==========
export async function studentLogin({ username, password }) {
  await delay()
  if (username === '2023001' && password === '123456') {
    return { code: 200, msg: '登录成功', data: { ...mockUser, password: undefined } }
  }
  if (username === '2023002' && password === '123456') {
    return { code: 200, msg: '登录成功', data: { ...mockUsers[1], password: undefined } }
  }
  return { code: 401, msg: '学号或密码错误', data: null }
}

export async function studentRegister({ username, password, realName, phone }) {
  await delay()
  return { code: 200, msg: '注册成功', data: { id: 4, username, realName, phone, avatar: '', createTime: new Date().toISOString() } }
}

export async function getStudentInfo(id) {
  await delay()
  const user = mockUsers.find(u => u.id === id) || mockUser
  return { code: 200, msg: 'success', data: { ...user, password: undefined } }
}

export async function updateStudentInfo(data) {
  await delay()
  return { code: 200, msg: '修改成功', data: { ...mockUser, ...data, password: undefined } }
}

// ========== 失物 API ==========
export async function getLostList(params = {}) {
  await delay()
  let list = [...mockLostList]
  if (params.typeId) list = list.filter(i => i.typeId === params.typeId)
  if (params.keyword) list = list.filter(i => i.goodsName.includes(params.keyword) || (i.goodsDesc || '').includes(params.keyword))
  if (params.address) list = list.filter(i => i.lostAddress.includes(params.address))
  return { code: 200, msg: 'success', data: { records: list, total: list.length } }
}

export async function getLostDetail(id) {
  await delay()
  const item = mockLostList.find(i => i.id === Number(id))
  return { code: 200, msg: 'success', data: item || null }
}

export async function publishLost(data) {
  await delay()
  return { code: 200, msg: '发布成功，等待管理员审核', data: { id: Date.now(), ...data, status: 0, statusText: '待审核', createTime: new Date().toISOString() } }
}

export async function deleteLost(id) {
  await delay()
  return { code: 200, msg: '删除成功', data: null }
}

export async function getMyLostList(userId) {
  await delay()
  const list = mockLostList.filter(i => i.userId === Number(userId))
  return { code: 200, msg: 'success', data: { records: list, total: list.length } }
}

// ========== 拾物 API ==========
export async function getFindList(params = {}) {
  await delay()
  let list = [...mockFindList]
  if (params.typeId) list = list.filter(i => i.typeId === params.typeId)
  if (params.keyword) list = list.filter(i => i.goodsName.includes(params.keyword) || (i.goodsDesc || '').includes(params.keyword))
  if (params.address) list = list.filter(i => i.findAddress.includes(params.address))
  return { code: 200, msg: 'success', data: { records: list, total: list.length } }
}

export async function getFindDetail(id) {
  await delay()
  const item = mockFindList.find(i => i.id === Number(id))
  return { code: 200, msg: 'success', data: item || null }
}

export async function publishFind(data) {
  await delay()
  return { code: 200, msg: '发布成功，等待管理员审核', data: { id: Date.now(), ...data, status: 0, statusText: '待审核', createTime: new Date().toISOString() } }
}

export async function deleteFind(id) {
  await delay()
  return { code: 200, msg: '删除成功', data: null }
}

export async function getMyFindList(userId) {
  await delay()
  const list = mockFindList.filter(i => i.userId === Number(userId))
  return { code: 200, msg: 'success', data: { records: list, total: list.length } }
}

// ========== 分类 API ==========
export async function getGoodsTypes() {
  await delay()
  return { code: 200, msg: 'success', data: goodsTypes }
}

// ========== 留言 API ==========
export async function getMessages(publishType, publishId) {
  await delay()
  const list = mockMessages.filter(m => m.publishType === Number(publishType) && m.publishId === Number(publishId))
  return { code: 200, msg: 'success', data: list }
}

export async function addMessage(data) {
  await delay()
  const newMsg = { id: Date.now(), ...data, fromUserName: '张三', createTime: new Date().toISOString() }
  mockMessages.push(newMsg)
  return { code: 200, msg: '留言成功', data: newMsg }
}

// ========== 认领 API ==========
export async function submitClaim(data) {
  await delay()
  return { code: 200, msg: '认领申请已提交，等待发布者确认', data: { id: Date.now(), ...data, checkStatus: 0, checkStatusText: '待审核', createTime: new Date().toISOString() } }
}

export async function getClaimsByUser(userId) {
  await delay()
  const list = mockClaims.filter(c => c.applyUserId === Number(userId))
  return { code: 200, msg: 'success', data: list }
}

// ========== 智能匹配 ==========
export async function smartMatch(keyword, typeId, address) {
  await delay(500)
  const matches = [
    { lostId: 1, findId: 1, lostName: 'iPhone 15 蓝色', findName: '白色蓝牙耳机', lostAddress: '图书馆三楼自习区', findAddress: '图书馆三楼', matchRate: '92%', reason: '同一地点（图书馆）+ 时间相近' },
    { lostId: 3, findId: 5, lostName: '高等数学（上）课本', findName: '英语四级真题', lostAddress: '教学楼A栋301教室', findAddress: '图书馆五楼', matchRate: '65%', reason: '均为学习用品' },
    { lostId: 5, findId: 3, lostName: '灰色连帽卫衣', findName: '黑色双肩书包', lostAddress: '第二食堂', findAddress: '操场', matchRate: '45%', reason: '均为个人物品，丢失时间相近' },
    { lostId: 4, findId: 6, lostName: '白色保温杯', findName: '粉色保温杯', lostAddress: '操场看台', findAddress: '第二食堂', matchRate: '78%', reason: '同类物品（水杯）+ 校园常见遗失品' }
  ]
  return { code: 200, msg: 'success', data: matches }
}

// ========== 管理员 API ==========
export async function adminLogin({ adminName, password }) {
  await delay()
  if (adminName === 'admin' && password === '123456') {
    return { code: 200, msg: '登录成功', data: { id: 1, adminName: 'admin', adminNick: '系统管理员' } }
  }
  return { code: 401, msg: '账号或密码错误', data: null }
}

export async function getStatistics() {
  await delay()
  return {
    code: 200,
    msg: 'success',
    data: {
      totalLost: mockLostList.length,
      totalFind: mockFindList.length,
      totalClaimed: mockLostList.filter(i => i.status === 3).length + mockFindList.filter(i => i.status === 3).length,
      totalUsers: mockUsers.length,
      typeStats: [
        { name: '手机数码', value: 3 },
        { name: '证件卡类', value: 3 },
        { name: '书籍文具', value: 2 },
        { name: '衣物箱包', value: 2 },
        { name: '水杯饰品', value: 2 },
        { name: '其他物品', value: 2 }
      ],
      monthlyTrend: [
        { month: '7月', lost: 2, find: 1, claimed: 1 },
        { month: '8月', lost: 3, find: 2, claimed: 2 },
        { month: '9月', lost: 5, find: 3, claimed: 4 },
        { month: '10月', lost: 4, find: 4, claimed: 3 },
        { month: '11月', lost: 6, find: 3, claimed: 5 },
        { month: '12月', lost: 4, find: 2, claimed: 1 }
      ],
      claimRate: 68.5
    }
  }
}

export async function auditLost(id, status) {
  await delay()
  const statusMap = { 1: '审核通过', 2: '审核驳回' }
  return { code: 200, msg: `已${statusMap[status] || '操作成功'}`, data: null }
}

export async function auditFind(id, status) {
  await delay()
  const statusMap = { 1: '审核通过', 2: '审核驳回' }
  return { code: 200, msg: `已${statusMap[status] || '操作成功'}`, data: null }
}

export async function getAllUsers() {
  await delay()
  return { code: 200, msg: 'success', data: mockUsers.map(u => ({ ...u, password: undefined })) }
}

export async function deleteUser(id) {
  await delay()
  return { code: 200, msg: '删除成功', data: null }
}

export async function getAllTypes() {
  await delay()
  return { code: 200, msg: 'success', data: goodsTypes }
}

export async function addType(data) {
  await delay()
  return { code: 200, msg: '添加成功', data: { id: Date.now(), ...data } }
}

export async function updateType(data) {
  await delay()
  return { code: 200, msg: '修改成功', data: null }
}

export async function deleteType(id) {
  await delay()
  return { code: 200, msg: '删除成功', data: null }
}

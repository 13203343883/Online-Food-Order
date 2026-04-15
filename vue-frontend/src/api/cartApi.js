import request from '@/utils/request'

/**
 * 购物车接口封装（和后端Controller一一对应）
 */
export const cartApi = {
  /**
   * 加购菜品
   * @param {Object} addDTO - 加购参数（对应后端CartAddDTO）
   */
  addCart: (addDTO) => request.post('/cart/add', addDTO),

  /**
   * 查询购物车列表
   * @param {String} userName - 用户名
   */
  getCartList: (userName) => request.get('/cart/list', { params: { userName } }),

  /**
   * 修改菜品数量
   * @param {Object} updateDTO - 修改参数（对应后端CartUpdateDTO）
   */
  updateQuantity: (updateDTO) => request.put('/cart/update', updateDTO),

  /**
   * 删除单个菜品
   * @param {String} userName - 用户名
   * @param {String} foodId - 菜品ID
   */
  deleteFood: (userName, foodId) => 
    request.delete('/cart/delete', { params: { userName, foodId } }),

  /**
   * 清空购物车
   * @param {String} userName - 用户名
   */
  clearCart: (userName) => request.delete('/cart/clear', { params: { userName } })
}
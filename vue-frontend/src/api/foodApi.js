import request from '@/utils/request'

export const foodApi = {
    /**
     * 获取所有菜品列表
     * 对应后端：GET /Food
     */
    getFoodList: () => request.get('/Food'),

    /**
     * 根据ID获取菜品详情
     * 对应后端：GET /Food/{id}
     * @param {number} id - 菜品ID
     */
    getFoodDetail: (id) => request.get(`/Food/${id}`),

    getAdmins: () => request.get('/Manage'),

    addFood: (food) => request.post(`/Manage/Food/add`,food),

    updateFood: (food) => request.put(`/Manage/Food/update`,food),

    deleteFood: (id) => request.delete(`/Manage/Food/delete/${id}`),
}
import api from './api';

export const getAiRecommendation = async (data, signal) => {
    try {
        const response = await api.post('/ai/recommend', data, {
            signal: signal // 将中断信号传递给 axios
        });

        if (typeof response.data === 'object') return response.data;
        if (typeof response.data === 'string') {
            try {
                const cleanJson = response.data.replace(/```json/g, '').replace(/```/g, '').trim();
                return JSON.parse(cleanJson);
            } catch (parseError) {
                return { error: "数据解析失败，AI 返回了非标准格式" };
            }
        }
        return response.data;
    } catch (error) {
        // 区分是用户手动取消，还是网络错误
        if (axios.isCancel(error)) {
            console.log('Request canceled', error.message);
            return { error: "已停止生成" }; // 返回特定的取消消息
        }
        console.error("API Error:", error);
        // 返回后端传来的具体错误信息，如果没有则显示默认
        return { error: error.response?.data?.msg || "网络请求失败或超时" };
    }
};
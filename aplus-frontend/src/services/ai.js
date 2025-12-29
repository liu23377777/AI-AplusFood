import api from './api';

export const getAiRecommendation = async (data) => {
    try {
        const response = await api.post('/ai/recommend', data);

        // 1. 如果 Axios 已经自动解析为对象了，直接返回
        if (typeof response.data === 'object') {
            return response.data;
        }

        // 2. 如果是字符串，尝试手动解析
        if (typeof response.data === 'string') {
            // 这里的 try-catch 是为了捕获你刚才遇到的那个 SyntaxError
            try {
                // 清理一下可能的 Markdown 标记再解析
                const cleanJson = response.data.replace(/```json/g, '').replace(/```/g, '').trim();
                return JSON.parse(cleanJson);
            } catch (parseError) {
                console.error("JSON 解析失败，AI 返回了脏数据:", response.data);
                return { error: "AI 返回数据格式异常，请重试" };
            }
        }

        return response.data;
    } catch (error) {
        console.error("API 请求失败:", error);
        return { error: "网络连接失败" };
    }
};
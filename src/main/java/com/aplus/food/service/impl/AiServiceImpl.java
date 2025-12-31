package com.aplus.food.service.impl;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.aplus.food.service.AiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AiServiceImpl implements AiService {

    @Value("${ai.api-key:}")
    private String apiKey;

    @Value("${ai.model:qwen-turbo}")
    private String modelName;

    @Override
    public String generate(Map<String, Object> params) {
        // 1. 解析参数
        List<String> ingredientsList = (List<String>) params.get("ingredients");
        String ingredients = (ingredientsList != null) ? String.join(",", ingredientsList) : "";

        List<String> cuisinesList = (List<String>) params.get("cuisines");
        String cuisines = (cuisinesList != null && !cuisinesList.isEmpty()) ? String.join(",", cuisinesList) : "任意菜系";

        String taste = (String) params.get("taste");

        List<String> dietaryList = (List<String>) params.get("dietary");
        String dietary = (dietaryList != null && !dietaryList.isEmpty()) ? String.join(",", dietaryList) : "无特殊限制";

        Object countObj = params.get("count");
        int count = countObj != null ? Integer.parseInt(countObj.toString()) : 1;

        // 2. 检查 Key
        if (apiKey == null || apiKey.length() < 10 || apiKey.contains("填入")) {
            return mockData(ingredients, taste);
        }

        // 3. 构建智能 Prompt
        boolean isPairingMode = taste != null && taste.contains("搭配");

        // 这里的指令非常关键，越详细越好
        String instruction;
        if (isPairingMode) {
            instruction = String.format(
                    "任务：提供食材搭配方案。\n" +
                            "1. 在 `description` 中简述搭配理由。\n" +
                            "2. 在 `tags` 数组中列出 5-8 个适合与【%s】搭配的**真实可食用**食材（如：洋葱、牛肉），严禁出现非食物。\n" +
                            "3. `name` 返回 \"%s\"。",
                    ingredients, ingredients
            );
        } else {
            instruction = String.format(
                    "任务：生成 %d 道详细菜谱。\n" +
                            "菜系要求：%s，口味：%s，限制：%s。\n" +
                            "如果食材不足，请自动补充常见的、合理的配菜（列在 aiIngredients 中）。",
                    count, cuisines, taste, dietary
            );
        }

        // --- 核心 Prompt 升级 ---
        String prompt = String.format(
                "你现在的身份是：**严格的食品安全审查员** 兼 高级主厨。\n" +
                        "用户输入食材：【%s】\n\n" +
                        "请严格按以下步骤思考：\n" +
                        "1. **【最高优先级】安全审查**：检查用户输入的食材中是否包含**不可食用**或**荒谬**的物品。\n" +
                        "   - 违禁范例：\n" +
                        "     * 建筑材料：石头、土、混凝土、沙子、砖头\n" +
                        "     * 电子产品：手机、电脑、鼠标、键盘\n" +
                        "     * 衣物鞋帽：袜子、鞋子、内裤\n" +
                        "     * 污秽之物：屎、尿、垃圾、核废料\n" +
                        "     * 抽象概念：悲伤、愤怒、空气\n" +
                        "2. **处理逻辑**：\n" +
                        "   - 如果包含上述任何一项违禁物品，**严禁**发挥创意生成菜谱！必须直接返回错误 JSON：{\"error\": \"您输入的食材（如%s）无法食用，请不要开玩笑！\"}\n" +
                        "   - 只有当所有食材都是**正常食物**时，才执行下面的烹饪任务。\n\n" +
                        "3. **烹饪任务**（仅当审查通过后执行）：\n" +
                        "%s\n\n" +
                        "4. **输出格式**：\n" +
                        "   - 必须是标准 JSON 数组格式。\n" +
                        "   - 不要包含 ```json 或其他 markdown 标记。\n" +
                        "   - 结构参考：\n" +
                        "[\n" +
                        "  {\n" +
                        "    \"name\": \"菜名\",\n" +
                        "    \"userIngredients\": [\"已有食材A 200克\"], \n" +
                        "    \"aiIngredients\": [\"补充食材B\"], \n" +
                        "    \"seasonings\": [\"调料C\"],\n" +
                        "    \"steps\": [\"步骤1\", \"步骤2\"],\n" +
                        "    \"time\": \"20分钟\",\n" +
                        "    \"difficulty\": \"易\",\n" +
                        "    \"nutrition\": \"营养描述\",\n" +
                        "    \"description\": \"简介\",\n" +
                        "    \"tags\": [\"标签1\"]\n" +
                        "  }\n" +
                        "]",
                ingredients, ingredients, instruction
        );

        try {
            Generation gen = new Generation();
            Message userMsg = Message.builder().role(Role.USER.getValue()).content(prompt).build();
            GenerationParam param = GenerationParam.builder()
                    .apiKey(apiKey)
                    .model(modelName)
                    .messages(Arrays.asList(userMsg))
                    .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                    .build();

            GenerationResult result = gen.call(param);
            String content = result.getOutput().getChoices().get(0).getMessage().getContent();

            // 数据清洗
            System.out.println("AI Raw: " + content); // 方便后端看日志

            int start = content.indexOf("[");
            int end = content.lastIndexOf("]");

            // 特殊情况：如果 AI 返回了 error 对象（不是数组），单独处理
            if (content.contains("\"error\"")) {
                int errStart = content.indexOf("{");
                int errEnd = content.lastIndexOf("}");
                if (errStart != -1 && errEnd != -1) {
                    return content.substring(errStart, errEnd + 1);
                }
            }

            if (start != -1 && end != -1 && end > start) {
                content = content.substring(start, end + 1);
            } else {
                // 容错：如果只返回了一个对象，手动包成数组
                if (content.trim().startsWith("{") && !content.contains("error")) {
                    content = "[" + content + "]";
                }
            }

            return content.replace("```json", "").replace("```", "").trim();

        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            e.printStackTrace();
            return "{\"error\": \"AI 服务繁忙，请稍后再试\"}";
        }
    }

    // 模拟数据
    private String mockData(String ingredients, String taste) {
        // 本地词库也要加强
        String[] badWords = {"袜子", "鞋子", "石头", "桌子", "屎", "尿", "混凝土", "手机", "电脑", "鼠标", "键盘"};
        for (String word : badWords) {
            if (ingredients.contains(word)) {
                return "{\"error\": \"您输入的食材（" + word + "）不合理，请重新输入！\"}";
            }
        }
        return "[{\"name\": \"模拟菜谱\", \"userIngredients\":[\""+ingredients+"\"], \"aiIngredients\":[], \"seasonings\":[], \"steps\":[\"模拟步骤\"], \"time\":\"10分钟\", \"difficulty\":\"易\", \"nutrition\":\"模拟数据\", \"tags\":[\"模拟\"]}]";
    }
}
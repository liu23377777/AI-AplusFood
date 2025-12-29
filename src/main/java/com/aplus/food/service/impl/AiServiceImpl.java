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

        String taste = (String) params.get("taste"); // 这里可能是 "微辣" 也可能是 "经典搭配"

        List<String> dietaryList = (List<String>) params.get("dietary");
        String dietary = (dietaryList != null && !dietaryList.isEmpty()) ? String.join(",", dietaryList) : "无特殊限制";

        // 获取期望数量
        Object countObj = params.get("count");
        int count = countObj != null ? Integer.parseInt(countObj.toString()) : 1;

        // 2. 检查 Key
        if (apiKey == null || apiKey.length() < 10 || apiKey.contains("填入")) {
            return mockData(ingredients, taste);
        }

        // 3. 构建智能 Prompt
        // 关键修改：区分“做菜模式”和“搭配模式”
        boolean isPairingMode = taste != null && taste.contains("搭配");

        String instruction;
        if (isPairingMode) {
            // --- 模式 A：食材搭配模式 ---
            instruction = String.format(
                    "用户想要查询【%s】的【%s】方案。\n" +
                            "1. 请在 JSON 的 `description` 字段简单描述为什么要这样搭配（营养或口感）。\n" +
                            "2. 【关键】请在 JSON 的 `tags` 数组中，**只列出 5-8 个推荐搭配的食材名称**（例如：[\"鸡蛋\", \"牛肉\", \"洋葱\"]），绝对不要放形容词！\n" +
                            "3. `name` 字段直接返回 \"%s\"。",
                    ingredients, taste, ingredients
            );
        } else {
            // --- 模式 B：菜谱生成模式 ---
            instruction = String.format(
                    "请生成 %d 道菜谱。已有食材：%s，菜系：%s，口味：%s，限制：%s。\n" +
                            "如果食材不足，可自动补充常见食材（在 aiIngredients 中列出）。",
                    count, ingredients, cuisines, taste, dietary
            );
        }

        String prompt = String.format(
                "你是一个食品专家。%s\n" +
                        "安全审查：如果包含非食材（袜子、石头等），只返回 {\"error\": \"您输入的食材不合理，请重新输入！\"}。\n" +
                        "返回格式：必须是标准 JSON %s，不要markdown标记。\n" +
                        "JSON结构参考：\n" +
                        "[\n" +
                        "  {\n" +
                        "    \"name\": \"菜名\",\n" +
                        "    \"userIngredients\": [\"已有食材A\"], \n" +
                        "    \"aiIngredients\": [\"补充食材B\"], \n" +
                        "    \"seasonings\": [\"调料C\"],\n" +
                        "    \"steps\": [\"步骤1\", \"步骤2\"],\n" +
                        "    \"time\": \"20分钟\",\n" +
                        "    \"difficulty\": \"易\",\n" +
                        "    \"nutrition\": \"营养描述\",\n" +
                        "    \"description\": \"搭配建议描述\",\n" +
                        "    \"tags\": [\"标签或搭配食材1\", \"标签或搭配食材2\"]\n" +
                        "  }\n" +
                        "]",
                instruction, (isPairingMode ? "数组(即使只有1个)" : "数组")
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

            // 5. 获取结果
            String content = result.getOutput().getChoices().get(0).getMessage().getContent();

            // 1. 打印原始结果到控制台（方便调试，出错时你看后端控制台就知道AI说了啥）
            System.out.println("AI原始返回: " + content);

            // 2. 截取第一个 '[' 和最后一个 ']' 之间的内容
            int start = content.indexOf("[");
            int end = content.lastIndexOf("]");

            if (start != -1 && end != -1 && end > start) {
                // 提取纯净的 JSON 数组字符串
                content = content.substring(start, end + 1);
            } else {
                // 如果没找到数组符号，尝试找花括号 {} (兼容单条数据情况)
                int startObj = content.indexOf("{");
                int endObj = content.lastIndexOf("}");
                if (startObj != -1 && endObj != -1) {
                    // 把它强行包装成数组，防止前端 map 报错
                    content = "[" + content.substring(startObj, endObj + 1) + "]";
                }
            }

            // 3. 再次清理可能残留的 Markdown 标记
            content = content.replace("```json", "").replace("```", "").trim();

            return content;

        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            e.printStackTrace();
            return "{\"error\": \"AI 服务繁忙，请稍后再试\"}";
        }
    }

    // 模拟数据 (本地兜底)
    private String mockData(String ingredients, String taste) {
        if (ingredients.contains("袜子") || ingredients.contains("石头")) {
            return "{\"error\": \"您输入的食材不合理，请重新输入！\"}";
        }
        // 如果是搭配模式，模拟返回食材 tag
        if (taste != null && taste.contains("搭配")) {
            return "[{\"name\": \"" + ingredients + "\", \"description\": \"模拟数据：建议搭配蛋白质丰富的食材。\", \"tags\": [\"鸡蛋\", \"牛肉\", \"洋葱\", \"青椒\", \"木耳\"]}]";
        }
        return "[{\"name\": \"模拟菜谱\", \"userIngredients\":[\""+ingredients+"\"], \"aiIngredients\":[], \"seasonings\":[], \"steps\":[\"模拟步骤\"], \"time\":\"10分钟\", \"difficulty\":\"易\", \"nutrition\":\"模拟数据\", \"tags\":[\"模拟\"]}]";
    }
}
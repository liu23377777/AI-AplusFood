package com.aplus.food.service.impl;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.aplus.food.mapper.SystemConfigMapper;
import com.aplus.food.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.net.SocketTimeoutException;
import java.util.*;

@Service
public class AiServiceImpl implements AiService {

    @Autowired
    private SystemConfigMapper configMapper;

    @Override
    public String generate(Map<String, Object> params) {
        String apiKey = configMapper.getValue("ai_api_key");
        String modelName = configMapper.getValue("ai_model");
        if(modelName == null) modelName = "qwen-turbo";

        List<String> ingredientsList = (List<String>) params.get("ingredients");
        String ingredients = (ingredientsList != null) ? String.join(",", ingredientsList) : "";
        String taste = (String) params.get("taste");
        List<String> dietaryList = (List<String>) params.get("dietary");
        String dietary = (dietaryList != null && !dietaryList.isEmpty()) ? String.join(",", dietaryList) : "无特殊限制";
        String restrictions = (String) params.get("restrictions");
        String bio = (String) params.get("bio");

        Object countObj = params.get("count");
        int count = countObj != null ? Integer.parseInt(countObj.toString()) : 1;

        if (apiKey == null || apiKey.length() < 10) {
            return "{\"error\": \"系统未配置 AI Key，请联系管理员！\"}";
        }

        boolean isPairingMode = taste != null && taste.contains("搭配");
        String instruction;

        if (isPairingMode) {
            instruction = String.format(
                    "任务：提供食材搭配方案。\n" +
                            "1. 在 `description` 中简述搭配理由。\n" +
                            "2. 在 `tags` 数组中列出 5-8 个适合与【%s】搭配的食材。\n" +
                            "3. `name` 返回 \"%s\"。", ingredients, ingredients
            );
        } else {
            instruction = String.format(
                    "任务：生成 %d 道菜谱。\n" +
                            "菜系：%s，口味：%s，限制：%s。\n" +
                            "忌口：%s。备注：%s。\n" +
                            "若食材不足，请自动补充常见配菜。",
                    count, params.get("cuisines"), taste, dietary,
                    (restrictions != null ? restrictions : "无"),
                    (bio != null ? bio : "无")
            );
        }

        // 优化 Prompt：降低误判概率，强调 JSON 格式
        String prompt = String.format(
                "你是一个食品专家。用户输入食材：【%s】。\n" +
                        "1. 【安全审查】仅当食材包含**绝对不可食用**物品（如石头、手机、粑粑、核废料）时，才返回：{\"error\": \"您输入的食材不合理，请重新输入！\"}。注意：鸡肉、猪肉等生肉是合理食材！\n" +
                        "2. 若食材正常，执行：%s\n" +
                        "3. **必须返回标准 JSON 数组**，无 Markdown。\n" +
                        "JSON结构：\n" +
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
                        "    \"tags\": [\"标签1\"]\n" +
                        "  }\n" +
                        "]",
                ingredients, instruction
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
            System.out.println("AI返回: " + content);
            int start = content.indexOf("[");
            int end = content.lastIndexOf("]");

            // 优先检查是否有错误信息
            if (content.contains("\"error\"")) {
                int errStart = content.indexOf("{");
                int errEnd = content.lastIndexOf("}");
                if (errStart != -1 && errEnd != -1) return content.substring(errStart, errEnd + 1);
            }

            if (start != -1 && end != -1 && end > start) {
                return content.substring(start, end + 1);
            } else {
                // 尝试修复单个对象没包数组的情况
                if (content.trim().startsWith("{")) return "[" + content + "]";
                return "{\"error\": \"AI 返回数据格式异常，请重试\"}";
            }

        } catch (ApiException e) {
            e.printStackTrace();
            return "{\"error\": \"AI 接口报错: " + e.getMessage() + "\"}";
        } catch (NoApiKeyException e) {
            return "{\"error\": \"API Key 无效或未配置\"}";
        } catch (InputRequiredException e) {
            return "{\"error\": \"输入内容为空\"}";
        } catch (Exception e) {
            e.printStackTrace();
            // 捕获超时或其他网络问题
            return "{\"error\": \"网络连接超时或是服务器内部错误，请稍后重试\"}";
        }
    }
}
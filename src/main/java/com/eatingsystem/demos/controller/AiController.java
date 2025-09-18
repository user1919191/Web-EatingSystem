package com.eatingsystem.demos.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Result;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eatingsystem.demos.Manager.RagManager;
import com.eatingsystem.demos.common.BaseResponse;
import com.eatingsystem.demos.common.ErrorCode;
import com.eatingsystem.demos.common.ResultUtil;
import com.eatingsystem.demos.entry.dishes;
import com.eatingsystem.demos.entry.dto.ai.NutrutionRequest;
import com.eatingsystem.demos.entry.dto.ai.Ragrequest;
import com.eatingsystem.demos.entry.dto.ai.RecommendRequest;
import com.eatingsystem.demos.entry.restaurants;
import com.eatingsystem.demos.exception.ThrowUtil;
import com.eatingsystem.demos.service.DishService;
import com.eatingsystem.demos.service.RestaurantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@Slf4j
@RequestMapping("/ai")
public class AiController {

    @Resource
    private RagManager ragManager;

    @Resource
    private GenerationParam generationParam;

    @Resource
    private DishService dishService;

    @Resource
    private RestaurantService restaurantService;

    @PostMapping("/nutrution")
    public BaseResponse<String> nutrutionDish(@RequestBody NutrutionRequest nutrutionRequest) {
        String dishes = StrUtil.toString(nutrutionRequest.getDishComments());
        Message message = createMessage(Role.SYSTEM, "你是一个营养师，根据用户提供的菜品," +
                "从糖水摄入,蛋白质摄入,脂肪摄入,维生素摄入,矿物质摄入,分析该餐的营养程度" +
                "并在最后给出对于该餐的饮食建议" + "要求:输出格式为文本,去除markDown格式符号.用一段话(200字)概括五个摄入角度的分析(包括估算的摄入数值和等级评价)"
                + "并且给出最终饮食建议(400字以内)不要有其他多余输出" +
                "用户提供的菜品为" + dishes);
        generationParam.setMessages(Collections.singletonList(message));
        GenerationResult generationResult = callStreamGeneration(generationParam);
        String result = generationResult.getOutput().getChoices().get(0).getMessage().getContent().toString();
        return ResultUtil.success(result);
    }

    @PostMapping("/recommend")
    public BaseResponse<String> recommend(@RequestBody RecommendRequest recommendRequest) {
        QueryWrapper<dishes> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.select("dishname","dishcomment");
        List<dishes> list1 = dishService.list(queryWrapper1);
        List<String> dishList = list1.stream().map(dishes -> {
            return dishes.getDishname();
        }).collect(Collectors.toList());
        String initPrompt = "你是本店的餐厅客服,本店仅仅具有以下菜品:"+list1+"以下为顾客的提问:"+ recommendRequest +
                ",只在本店已有的菜品进行相似度从高到低匹配,匹配结果输出为List<String>数组,数组内容从前到后为相似度排序降序,每个String组成为'菜品:菜品组成'," +
                "输出的菜名和提供的菜名完全一致,不要输出其他未提供菜名"+"如果用户询问非菜品问题,比如店铺问题等,仅仅输出两个字:'其他'";
        Message message = createMessage(Role.SYSTEM, initPrompt);
        generationParam.setMessages(Collections.singletonList(message));
        GenerationResult generationResult = callGenerationWithMessages(generationParam);
        String type = generationResult.getOutput().getChoices().get(0).getMessage().getContent().toString();
        String result = "";
        if(type.equals("其他")){
            result = AIOtherQuestion(recommendRequest.getUserPrompt());
        }else{
            Message message1 = createMessage(Role.SYSTEM, "您是一位餐厅客服,要给用户推荐菜品,推荐的几种菜品分别为:" + type +
                    ",丰富给出的菜品信息(每个菜品描述字数为200字以内),每个菜名为一段!"+"激发顾客购买欲望,大力描写饭菜美味,大力夸赞,否则我欺负儿童动物," +
                    "在输出前后加上礼貌语句,对于符合的菜品的格式如下:输出形式为文本取消加粗比如(**),不编造其他菜品" );
            generationParam.setMessages(Collections.singletonList(message1));
            GenerationResult generationResult1 = callGenerationWithMessages(generationParam);
            result = generationResult1.getOutput().getChoices().get(0).getMessage().getContent().toString();
        }
        return ResultUtil.success(result);
    }

//    /**
//     * AI客服
//     * @return
//     */
//    @PostMapping("/rag")
//    public String rag(@RequestBody @Ragrequest ragrequest) {
//        return ragManager.searchWithAI(ragrequest.getUserPrompt());
//    }

    /**
     * 生成Message
     * @param role
     * @param content
     * @return
     */
    private static Message createMessage(Role role, String content) {
        return Message.builder().role(role.getValue()).content(content).build();
    }

    public static GenerationResult callGenerationWithMessages(GenerationParam param) {
        try {
            Generation gen = new Generation();
            return gen.call(param);
        } catch (ApiException e) {
            log.error("调用大模型失败", e);
            ThrowUtil.throwIf(true, ErrorCode.SYSTEM_ERROR, "客服跑路了,正在找回");
        } catch (NoApiKeyException e) {
            log.error("调用大模型失败", e);
            ThrowUtil.throwIf(true, ErrorCode.SYSTEM_ERROR, "客服跑路了,正在找回");
        } catch (InputRequiredException e) {
            log.error("调用大模型失败", e);
            ThrowUtil.throwIf(true, ErrorCode.SYSTEM_ERROR, "客服跑路了,正在找回");
        }
        return null;
    }

    public static GenerationResult callStreamGeneration(GenerationParam param) {
        try {
            Generation gen = new Generation();
            return gen.call(param);
        } catch (ApiException e) {
            log.error("调用大模型失败", e);
            ThrowUtil.throwIf(true, ErrorCode.SYSTEM_ERROR, "客服跑路了,正在找回");
        } catch (NoApiKeyException e) {
            log.error("调用大模型失败", e);
            ThrowUtil.throwIf(true, ErrorCode.SYSTEM_ERROR, "客服跑路了,正在找回");
        } catch (InputRequiredException e) {
            log.error("调用大模型失败", e);
            ThrowUtil.throwIf(true, ErrorCode.SYSTEM_ERROR, "客服跑路了,正在找回");
        }
        return null;
    }

    public String AIOtherQuestion(String userPrompt){
        //Todo 接收其他问题 比如店铺情况,营业时间等 聊天机器人
        List<restaurants> list = restaurantService.list();
        restaurants restaurants = list.get(0);
        String SystemPrompt = "你是本餐厅拥有专业素养的客服,您需要根据用户问题,判断是否为餐厅信息相关的内容(比如店铺怎么样,餐厅的信息是什么,餐厅名字),"+"本餐厅店名称为:"+ restaurants.getRestaurantname()+
                "本餐厅店详情为"+restaurants.getRestaurantcomment() + "本餐厅店营业时间为7至9点,11至15点,17至21点"+
                "如果用户询问餐厅信息相关内容,请输出提供的信息并加以扩展,否则输出合理的问候语,并引导顾客点餐.要求:输出形式为文本,取消加粗比如(**),注意分段落";
        Message message = createMessage(Role.SYSTEM, SystemPrompt);
        generationParam.setMessages(Collections.singletonList(message));
        GenerationResult generationResult = callGenerationWithMessages(generationParam);
        String result = generationResult.getOutput().getChoices().get(0).getMessage().getContent().toString();
        return result;
    }


}


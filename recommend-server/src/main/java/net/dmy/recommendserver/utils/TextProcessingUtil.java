package net.dmy.recommendserver.utils;

import com.huaban.analysis.jieba.JiebaSegmenter;
import com.huaban.analysis.jieba.SegToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 文本处理工具类
 */
@Slf4j
@Component
public class TextProcessingUtil {

    private static final Pattern CHINESE_PATTERN = Pattern.compile("[\\u4e00-\\u9fa5]");
    private static final Pattern NON_WORD_PATTERN = Pattern.compile("[^\\w\\u4e00-\\u9fa5]");
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "的", "了", "和", "与", "或", "及", "等", "是", "在", "我", "你", "他", "她", "它", 
            "们", "这", "那", "有", "个", "为", "以", "之", "吗", "于", "中", "对", "上", "下", 
            "前", "后", "来", "去", "都", "将", "从", "但", "被", "其", "所", "到", "一", "也", 
            "就", "要", "会", "很", "可以", "能", "好", "如", "同", "一个", "而", "已", "才", "把"
    ));
    
    private final JiebaSegmenter segmenter = new JiebaSegmenter();

    /**
     * 对文本进行分词
     */
    public List<String> tokenize(String text) {
        log.debug("开始对文本进行分词: {}", text != null ? (text.length() > 100 ? text.substring(0, 100) + "..." : text) : null);
        
        if (text == null || text.trim().isEmpty()) {
            log.debug("文本为空，返回空列表");
            return Collections.emptyList();
        }
        
        // 将文本转换为小写
        String cleanText = text.toLowerCase();
        log.debug("转换为小写后的文本: {}", cleanText.length() > 100 ? cleanText.substring(0, 100) + "..." : cleanText);
        
        // 使用jieba分词
        List<SegToken> tokens = segmenter.process(cleanText, JiebaSegmenter.SegMode.SEARCH);
        log.debug("jieba分词后得到{}个词", tokens.size());
        
        // 过滤停用词和非中文词（保留英文和数字）
        List<String> result = tokens.stream()
                .map(token -> token.word)
                .filter(word -> !word.isEmpty() && !STOP_WORDS.contains(word) && 
                       (CHINESE_PATTERN.matcher(word).find() || word.matches(".*[a-zA-Z0-9]+.*")))
                .collect(Collectors.toList());
        
        log.debug("过滤停用词后剩余{}个词: {}", result.size(), result);
        return result;
    }

    /**
     * 计算文档的TF-IDF向量
     */
    public Map<String, Double> calculateTfIdf(String document, Map<String, Integer> documentFrequency, int totalDocuments) {
        log.debug("开始计算TF-IDF向量，文档长度={}, 语料库大小={}", document != null ? document.length() : 0, totalDocuments);
        
        // 分词
        List<String> tokens = tokenize(document);
        if (tokens.isEmpty()) {
            log.debug("分词结果为空，返回空向量");
            return Collections.emptyMap();
        }
        
        // 计算词频 (TF)
        log.debug("计算词频(TF)...");
        Map<String, Double> tfMap = new HashMap<>();
        for (String token : tokens) {
            tfMap.put(token, tfMap.getOrDefault(token, 0.0) + 1.0);
        }
        
        // 输出词频较高的词
        log.debug("词频计算结果(TOP 10):");
        tfMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> log.debug("词: {}, 出现次数: {}", entry.getKey(), entry.getValue()));
        
        // 归一化词频
        int tokenCount = tokens.size();
        for (Map.Entry<String, Double> entry : tfMap.entrySet()) {
            entry.setValue(entry.getValue() / tokenCount);
        }
        
        log.debug("归一化词频后(TOP 10):");
        tfMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> log.debug("词: {}, 归一化TF: {}", entry.getKey(), entry.getValue()));
        
        // 计算TF-IDF
        log.debug("计算TF-IDF...");
        Map<String, Double> tfIdfMap = new HashMap<>();
        for (Map.Entry<String, Double> entry : tfMap.entrySet()) {
            String term = entry.getKey();
            double tf = entry.getValue();
            
            // 计算IDF
            int df = documentFrequency.getOrDefault(term, 0);
            double idf = Math.log((double) totalDocuments / (df + 1.0));
            
            // 计算TF-IDF
            double tfIdf = tf * idf;
            tfIdfMap.put(term, tfIdf);
            
            log.trace("词: {}, TF: {}, 出现文档数: {}, IDF: {}, TF-IDF: {}", 
                     term, tf, df, idf, tfIdf);
        }
        
        // 输出TF-IDF较高的词
        log.debug("TF-IDF计算结果(TOP 10):");
        tfIdfMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> log.debug("词: {}, TF-IDF: {}", entry.getKey(), entry.getValue()));
        
        return tfIdfMap;
    }

    /**
     * 计算两个向量的余弦相似度
     */
    public double cosineSimilarity(Map<String, Double> vector1, Map<String, Double> vector2) {
        log.debug("计算余弦相似度，向量1大小={}, 向量2大小={}", vector1.size(), vector2.size());
        
        if (vector1.isEmpty() || vector2.isEmpty()) {
            log.debug("至少有一个向量为空，相似度为0");
            return 0.0;
        }
        
        // 计算公共词汇
        Set<String> commonTerms = new HashSet<>(vector1.keySet());
        commonTerms.retainAll(vector2.keySet());
        log.debug("两个向量共有{}个共同词汇", commonTerms.size());
        
        // 计算点积
        double dotProduct = 0.0;
        for (Map.Entry<String, Double> entry : vector1.entrySet()) {
            String term = entry.getKey();
            if (vector2.containsKey(term)) {
                double product = entry.getValue() * vector2.get(term);
                dotProduct += product;
                log.trace("共同词汇: {}, 向量1权重: {}, 向量2权重: {}, 乘积: {}", 
                         term, entry.getValue(), vector2.get(term), product);
            }
        }
        
        // 计算向量模长
        double norm1 = Math.sqrt(vector1.values().stream().mapToDouble(val -> val * val).sum());
        double norm2 = Math.sqrt(vector2.values().stream().mapToDouble(val -> val * val).sum());
        
        log.debug("点积: {}, 向量1模长: {}, 向量2模长: {}", dotProduct, norm1, norm2);
        
        // 计算余弦相似度
        double similarity = dotProduct / (norm1 * norm2);
        log.debug("计算得到的余弦相似度: {}", similarity);
        
        return similarity;
    }
} 
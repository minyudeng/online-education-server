package net.dmy.courseserver.repository;

import net.dmy.courseserver.model.document.CourseDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * 课程文档Repository，用于Elasticsearch操作
 */
public interface CourseDocumentRepository extends ElasticsearchRepository<CourseDocument, Long> {

}
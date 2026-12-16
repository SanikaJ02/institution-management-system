package com.marvellous.MarvellousFullstackPortal.Repository;

import com.marvellous.MarvellousFullstackPortal.Entity.Student;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StudentRepository extends MongoRepository<Student, ObjectId> {
    List<Student> findByBatchId(ObjectId batchId);
}

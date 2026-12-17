package com.marvellous.MarvellousFullstackPortal.Entity;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "BatchDetails")
@Getter
@Setter
public class BatchEntry
{
    @Id
    private ObjectId id;

    private String name;
    private int fees;
    private ObjectId facultyId;
}

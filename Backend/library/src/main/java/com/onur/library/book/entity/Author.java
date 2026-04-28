package com.onur.library.book.entity;

import com.onur.library.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "author")
public class Author extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    //Kitap ile manytomany ilişkiye şuan için ihtiyaç duymadım.

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

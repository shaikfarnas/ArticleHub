package com.article.hub.rest;

import com.article.hub.entity.Article;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping(path="/article")
public interface ArticleRest {

    @PostMapping(path="/addNewArticle")
    ResponseEntity<?> addNewArticle(@RequestBody Article article);

    @GetMapping(path="/getAllArticle")
    ResponseEntity<?> getAllArticle();

    @GetMapping(path="/getAllPublishedArticle")
    ResponseEntity<?> getAllPublishedArticle();

    @PostMapping(path="/updateArticle")
    ResponseEntity<?> updateArticle(@RequestBody Article article);

    @GetMapping(path="/deleteArticle/{id}") //the id should be same in Getmapping path and deleteArticle method parameter id
    ResponseEntity<?> deleteArticle(@PathVariable Integer id);

}

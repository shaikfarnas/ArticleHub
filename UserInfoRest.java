package com.article.hub.rest;

import com.article.hub.entity.AuthRequest;
import com.article.hub.entity.UserInfo;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping(path="/appuser")
public interface UserInfoRest {

    @PostMapping(path = "/addNewAppuser")
    ResponseEntity<?> addNewAppuser(@RequestBody(required=true) UserInfo userInfo);


    @PostMapping(path="/login")
    ResponseEntity<?> login(@RequestBody(required=true) AuthRequest authRequest);

    @GetMapping(path="/getAllAppuser")
    ResponseEntity<?> getAllAppuser();

    @PostMapping("/updateUserStatus")
    ResponseEntity<?> updateUserStatus(@RequestBody(required = true) UserInfo userInfo);


    @GetMapping(path="/checkToken")
    ResponseEntity<?> checkToken();

    @PostMapping("/updateUser")
    ResponseEntity<?> updateUser(@RequestBody(required = true) UserInfo userInfo);



}

package com.article.hub.serviceImpl;
import com.article.hub.dao.UserInfoRepository;
import com.article.hub.entity.AuthRequest;
import com.article.hub.entity.UserInfo;
import com.article.hub.filter.JwtAuthFilter;
import com.article.hub.jwtService.JwtService;
import com.article.hub.jwtService.UserInfoDetails;
import com.article.hub.service.UserInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.Objects;
import java.util.Optional;

@Service // Add this annotation creation of bean
public class UserInfoServiceImpl implements UserInfoService {

    Logger log = LoggerFactory.getLogger(UserInfoServiceImpl.class);

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtAuthFilter jwtAuthFilter;
    @Override
    public ResponseEntity<?> addNewAppuser(UserInfo userInfo) {
        try {
            if (!validateUserInfo(userInfo)) {
                return new ResponseEntity<>("{\"message\":\"Missing Required Data\"}", HttpStatus.BAD_REQUEST);}
            Optional<UserInfo> db = userInfoRepository.findByEmail(userInfo.getEmail());
            if (db.isPresent()) {
                return new ResponseEntity<>("{\"message\":\"Email Already Exist\"}", HttpStatus.BAD_REQUEST);}
            userInfo.setPassword(encoder.encode(userInfo.getPassword()));
            userInfo.setIsDeletable("true");
            userInfo.setStatus("false");
            userInfo.setEmail(userInfo.getEmail().toLowerCase());
            userInfoRepository.save(userInfo);
            return new ResponseEntity<>("{\"message\":\"SignUp Successful\"}", HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception in addNewUser : {}", e);}
        return new ResponseEntity<>("{\"message\":\"Something_went_wrong\"}", HttpStatus.INTERNAL_SERVER_ERROR);
    }
    private boolean validateUserInfo(UserInfo userInfo) {
        return !Objects.isNull(userInfo) && StringUtils.hasText(userInfo.getName())
                && StringUtils.hasText(userInfo.getEmail()) && StringUtils.hasText(userInfo.getPassword());}
    private void registerUser(UserInfo userInfo) {
        userInfo.setPassword(encoder.encode(userInfo.getPassword()));
        userInfo.setIsDeletable("true");
        userInfo.setStatus("false");
        userInfo.setEmail(userInfo.getEmail().toLowerCase());
        userInfoRepository.save(userInfo);}
   /* @Override
    public ResponseEntity<?> login(AuthRequest authRequest) {
       try{
           Authentication authentication=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getEmail().toLowerCase(), authRequest.getPassword()));
           if(authentication!=null && authentication.isAuthenticated()){

               UserInfoDetails userInfoDetails=(UserInfoDetails) authentication.getPrincipal();
               if("true".equalsIgnoreCase(userInfoDetails.getStatus())){
                   return new ResponseEntity<>("{\"token\":\""+jwtService.generateToken(authRequest.getEmail().toLowerCase())+"\"}", HttpStatus.OK);
               }
               else{
                   return new ResponseEntity<>("{\"message\":\"Wait for admin approval.\"}", HttpStatus.BAD_REQUEST);}
           }
           else{
               throw new UsernameNotFoundException("Invalid user request !");
           }
       }catch(BadCredentialsException e){
           return new ResponseEntity<>("{\"message\":\"Invalid credentials\"}", HttpStatus.UNAUTHORIZED);
       }
       catch(UsernameNotFoundException ex)
       {
           throw ex;
       }
       catch (Exception e) {
            log.error("Exception in login : {}", e);
       }
       return new ResponseEntity<>("{\"message\":\"Something_went_wrong\"}", HttpStatus.INTERNAL_SERVER_ERROR);
    }*/
   @Override
   public ResponseEntity<?> login(AuthRequest authRequest) {
       try {// 1. First find the user by email
           Optional<UserInfo> userOpt = userInfoRepository.findByEmail(authRequest.getEmail().toLowerCase());
           if (userOpt.isEmpty()) {
               return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                       .body("{\"message\":\"Invalid credentials\"}");
           }UserInfo user = userOpt.get();// 2. Check status BEFORE authentication
           if (!"true".equalsIgnoreCase(user.getStatus())) {
               return ResponseEntity.status(HttpStatus.FORBIDDEN)
                       .body("{\"message\":\"Wait for admin approval\"}");
           }// 3. Only attempt authentication for approved users
           Authentication authentication = authenticationManager.authenticate(
                   new UsernamePasswordAuthenticationToken(
                           authRequest.getEmail().toLowerCase(),
                           authRequest.getPassword()
                   )
           );// 4. Generate token
           String token = jwtService.generateToken(authRequest.getEmail().toLowerCase());
           return ResponseEntity.ok("{\"token\":\"" + token + "\"}");

       } catch (BadCredentialsException e) {
           return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                   .body("{\"message\":\"Invalid credentials\"}");
       } catch (Exception e) {
           log.error("Login error", e);
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                   .body("{\"message\":\"Login failed\"}");
       }}
    @Override
    public ResponseEntity<?> getAllAppuser() {
       try{

           return new ResponseEntity<>(userInfoRepository.getAllAppuser(jwtAuthFilter.getEmail()),HttpStatus.OK);
       }catch(Exception e){
           log.error("Exception in getAllAppuser : {}", e.getMessage());

       }
        return new ResponseEntity<>("{\"message\":\"Something went wrong\"}", HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @Override
    public ResponseEntity<?> updateUserStatus(UserInfo userInfo) {
        try{

            if(!Objects.isNull(userInfo)&& !Objects.isNull(userInfo.getId()) && !Objects.isNull(userInfo.getStatus())){

                  Integer updateCount= userInfoRepository.updateUserStatus(userInfo.getStatus(),userInfo.getId());
                  if(updateCount==0){
                      return new ResponseEntity<>("{\"message\":\"User id doesn't exist\"}", HttpStatus.BAD_REQUEST);

                  }
                  else {
                      return new ResponseEntity<>("{\"message\":\"User Updated Successfully\"}", HttpStatus.OK);

                  }
            }
            else{
                return new ResponseEntity<>("{\"message\":\"Invalid data\"}", HttpStatus.BAD_REQUEST);
            }
        }catch(Exception e){
            log.error("Exception in updateUserStatus : {}", e.getMessage());

        }
        return new ResponseEntity<>("{\"message\":\"Something went wrong\"}", HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @Override
    public ResponseEntity<?> checkToken() {
       return new ResponseEntity<>("{\"message\":\"true\"}", HttpStatus.OK);
    }
    @Override
    public ResponseEntity<?> updateUser(UserInfo userInfo) {
        try{

            /*Optional<UserInfo> optionalUserInfo = userInfoRepository.findById(userInfo.getId());
            if (optionalUserInfo.isPresent()) {
                return new ResponseEntity<>("{\"message\":\"User not found.\"}", HttpStatus.BAD_REQUEST);

            }*/
            Optional<UserInfo> optionalUserInfo = userInfoRepository.findById(userInfo.getId());
            if (!optionalUserInfo.isPresent()) {
                return new ResponseEntity<>("{\"message\":\"User not found.\"}", HttpStatus.BAD_REQUEST);
            }

            UserInfo userInfo1=optionalUserInfo.get();
            userInfo1.setEmail(userInfo.getEmail());
            userInfo1.setName(userInfo.getName());
            userInfoRepository.save(userInfo1);
            return new ResponseEntity<>("{\"message\":\"User updated Successfully\"}", HttpStatus.OK);

        }catch(Exception e){
            log.error("Exception in updateUser : {}", e.getMessage());

        }
        return new ResponseEntity<>("{\"message\":\"Something went wrong\"}", HttpStatus.INTERNAL_SERVER_ERROR);

    }
}
/* test1@malinator.com test*/
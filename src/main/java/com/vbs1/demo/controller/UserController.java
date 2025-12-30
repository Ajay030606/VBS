package com.vbs1.demo.controller;

import com.vbs1.demo.dto.DisplayDto;
import com.vbs1.demo.dto.LoginDto;
import com.vbs1.demo.dto.UpdateDto;
import com.vbs1.demo.models.History;
import com.vbs1.demo.models.Transaction;
import com.vbs1.demo.models.User;
import com.vbs1.demo.repositories.HistoryRepo;
import com.vbs1.demo.repositories.TransactionRepo;
import com.vbs1.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserRepo userRepo;

    @Autowired
    HistoryRepo historyRepo;

    @Autowired
    TransactionRepo transactionRepo;


    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Signup Successful";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user = userRepo.findByUsername(u.getUsername());

        if (user==null)
        {
            return "User not Found";
        }

        if (!u.getPassword().equals(user.getPassword()))
        {
            return "Password Incorrect";
        }

        if (!u.getRole().equals(user.getRole()))
        {
            return "Password Incorrect";
        }

        return String.valueOf(user.getId());
    }


    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id)
    {
        User user = userRepo.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());

        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user = userRepo.findById(obj.getId()).orElseThrow(()->new RuntimeException("Not Found"));
        if(obj.getKey().equalsIgnoreCase("name"))
        {
            if (user.getName().equals(obj.getValue())) return "Cannot Be Same user Name";
            user.setName(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("password"))
        {
            if (user.getPassword().equals(obj.getValue())) return "Cannot Be Same Password";
            user.setPassword(obj.getValue());
        }
        else if (obj.getKey().equalsIgnoreCase("email"))
        {
            if (user.getEmail().equals(obj.getValue())) return "Cannot Be Same Email";
            User user2 = userRepo.findByEmail(obj.getValue());
            if (user2 != null) return "Email Already Exists";
            user.setEmail(obj.getValue());
        }
        else
        {
            return "Invalide key";
        }

        userRepo.save(user);
        return "Updated Successfully";
    }

    @PostMapping("/add/{adminId}")
    public String add(@RequestBody User user, @PathVariable int adminId)
    {
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" Crreated user "+user.getUsername());
        userRepo.save(user);
        if (user.getBalance()>0)
        {
            User user2 = userRepo.findByUsername(user.getUsername());
            Transaction t = new Transaction();
            t.setAmount(user.getBalance());
            t.setCurrBalance(user.getBalance());
            t.setDescription("Rs "+user.getBalance()+" Deposited Successful");
            t.setUserId(user2.getId());
            transactionRepo.save(t);
        }

        historyRepo.save(h1);

        return "Added Successfully";
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String delet(@PathVariable int userId , @PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(()->new RuntimeException("Not found"));

        if (user.getBalance()>0)
        {
            return "Balance Should be zero";
        }
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" Deleted User "+user.getUsername());
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User Deleted Successfully";
    }

    @GetMapping("/users")
    public List<User> getAllUser(@RequestParam String sortBy, @RequestParam String order)
    {
        Sort sort;
        if (order.equalsIgnoreCase("desc"))
        {
            sort = Sort.by(sortBy).descending();
        }
        else
        {
            sort = Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }

    @GetMapping("/users/{keyword}")
    public List<User> getUser(@PathVariable String keyword)
    {
        return userRepo.findByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }

}

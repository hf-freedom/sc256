package com.library.controller;

import com.library.common.Result;
import com.library.dto.BorrowResult;
import com.library.entity.Borrow;
import com.library.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrows")
@CrossOrigin
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @GetMapping
    public Result<List<Borrow>> getAllBorrows() {
        return Result.success(borrowService.getAllBorrows());
    }

    @GetMapping("/user/{userId}")
    public Result<List<Borrow>> getBorrowsByUser(@PathVariable Long userId) {
        return Result.success(borrowService.getBorrowsByUser(userId));
    }

    @PostMapping("/borrow")
    public Result<Borrow> borrowBook(@RequestParam Long userId, @RequestParam Long bookId) {
        BorrowResult result = borrowService.borrowBook(userId, bookId);
        if (!result.isSuccess()) {
            return Result.error(result.getMessage());
        }
        return Result.success(result.getBorrow());
    }

    @PostMapping("/return/{borrowId}")
    public Result<Borrow> returnBook(@PathVariable Long borrowId) {
        Borrow borrow = borrowService.returnBook(borrowId);
        if (borrow == null) {
            return Result.error("还书失败");
        }
        return Result.success(borrow);
    }

    @PostMapping("/renew/{borrowId}")
    public Result<Borrow> renewBook(@PathVariable Long borrowId) {
        Borrow borrow = borrowService.renewBook(borrowId);
        if (borrow == null) {
            return Result.error("续借失败，请检查续借条件");
        }
        return Result.success(borrow);
    }

    @PostMapping("/process-overdue")
    public Result<String> processOverdueBooks() {
        borrowService.processOverdueBooks();
        return Result.success("逾期处理完成");
    }

    @PostMapping("/recover-credit")
    public Result<String> recoverCredit() {
        borrowService.recoverCredit();
        return Result.success("信用分恢复完成");
    }
}

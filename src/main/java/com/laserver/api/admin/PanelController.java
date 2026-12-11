package com.laserver.api.admin;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
class PanelController {
    private final PanelAccounts accounts;
    private final RecentRequests requests;

    @GetMapping({"","/"})
    String index(@RequestParam(defaultValue="") String q, Model model) {
        model.addAttribute("accounts", accounts.search(q));
        model.addAttribute("q", q);
        return "admin/accounts";
    }

    @GetMapping("/accounts/{id}")
    String detail(@PathVariable String id, Model model, HttpServletResponse response) {
        var account = accounts.find(id);
        if (account.isEmpty()) response.setStatus(404);
        model.addAttribute("account", account.orElse(null));
        model.addAttribute("friends", accounts.friends(id));
        model.addAttribute("currencies", PanelAccounts.CURRENCIES);
        return "admin/detail";
    }

    @PostMapping("/accounts/{id}")
    String change(@PathVariable String id, @RequestParam String action,
                  @RequestParam(defaultValue="") String currency, @RequestParam(defaultValue="") String value,
                  @RequestParam(defaultValue="0") String days, @RequestParam(defaultValue="") String reason,
                  @RequestParam(defaultValue="") String friend, RedirectAttributes redirect) {
        try {
            if ("friendTree".equals(action)) accounts.unlockFriendTree(id, friend);
            else accounts.change(id,action,currency,value,days,reason);
            redirect.addFlashAttribute("notice","操作已完成");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("notice",e.getMessage());
        }
        redirect.addAttribute("id",id);
        return "redirect:/admin/accounts/{id}";
    }

    @GetMapping("/requests")
    String monitor(@RequestParam(defaultValue="false") boolean rows, Model model) {
        model.addAttribute("entries", requests.latest());
        return rows ? "admin/requests :: rows" : "admin/requests";
    }
}

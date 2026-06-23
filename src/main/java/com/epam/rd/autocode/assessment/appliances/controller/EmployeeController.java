package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.persistence.PostRemove;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final OrderService orderService;

    @GetMapping
    public String getAllEmployees(Model model) {

        model.addAttribute("employees", employeeService.getAll());
        return "employee/employees";
    }

    @GetMapping ("/add")
    public String addEmployeeForm(Model model) {

        model.addAttribute("employee", new Employee());
        return "employee/newEmployee";
    }

    @PostMapping("/add-employee")
    public String saveEmployee(@Valid @ModelAttribute Employee employee,
                               BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "employee/newEmployee";
        }

        employeeService.save(employee);
        return "redirect:/employees";
    }

    @GetMapping("/edit")
    public String editOwnProfileForm(Model model, Principal principal) {

        String currentUsername = principal.getName();

        Employee employee = employeeService.getAll().stream().filter(
                employee1 -> employee1.getEmail().equals(currentUsername)
                || employee1.getName().equals(currentUsername)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + currentUsername));

        model.addAttribute("employee", employee);
        return "employee/editEmployee";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @RequestParam(required = false) String lang) {
        List<Orders> ordersList = orderService.getAllOrders().stream()
                .filter(orders -> orders.getEmployee().getId().equals(id)).toList();

        if (!ordersList.isEmpty()) {
            String redirectUrl = "redirect:/employees?error=has-orders";
            if (lang != null) {
                redirectUrl += "&lang=" + lang;
            }
            return redirectUrl;
        }
        employeeService.deleteById(id);

       String redirectUrl = "redirect:/appliances";
       if (lang != null) {
           redirectUrl += "?lang=" + lang;
       }
       return redirectUrl;
    }

    @PostMapping("/edit")
    public String updateOwnProfile(@Valid @ModelAttribute Employee employee,
                                   BindingResult bindingResult,
                                   @RequestParam(required = false) String lang) {
        if (bindingResult.hasErrors()) {
            return "employee/editEmployee";
        }
        employeeService.update(employee);

        String redirectUrl = "redirect:/appliances";
        if (lang != null) {
            redirectUrl +="?lang=" + lang;
        }
        return redirectUrl;
    }

    @PostMapping("/delete")
    public String deleteOwnProfile(Principal principal,
                                   HttpServletRequest request,
                                   HttpServletResponse response,
                                   @RequestParam(required = false) String lang) {
        String currentUsername= principal.getName();

        Employee employee = employeeService.getAll().stream()
                .filter(employee1 -> employee1.getEmail().equals(currentUsername)
                                || employee1.getName().equals(currentUsername)).findFirst()
                .orElse(null);

        if (employee != null) {
            List<Orders> ordersList = orderService.getAllOrders().stream()
                    .filter(orders -> orders.getEmployee() != null &&
                            orders.getEmployee().getId().equals(employee.getId()))
                    .toList();
            if (!ordersList.isEmpty()) {
                String redirectUrl = "redirect:/appliances?error=has-orders";
                if (lang != null) {
                    redirectUrl += "&lang=" + lang;
                }
                return redirectUrl;
            }

            employeeService.deleteById(employee.getId());

            org.springframework.security.core.Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
            }
        }

        String redirectUrl = "redirect:/appliances";
        if (lang != null) {
            redirectUrl +="?lang" + lang;
        }
        return redirectUrl;

    }
}

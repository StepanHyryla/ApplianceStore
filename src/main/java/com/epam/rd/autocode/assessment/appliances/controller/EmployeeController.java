package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        List<Orders> ordersList = orderService.getAllOrders().stream()
                .filter(orders -> orders.getEmployee().getId().equals(id)).toList();
        if (!ordersList.isEmpty()) {
            return "redirect:/employees?error=access-denied";
        }
        employeeService.deleteById(id);
        return "redirect:/employees";
    }
}

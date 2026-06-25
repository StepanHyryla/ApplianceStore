package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.exception.EmployeeNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
    private final ModelMapper modelMapper;

    @GetMapping
    public String getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        List<EmployeeDto> allEmployees = employeeService.getAll().stream()
                .map(employee -> modelMapper.map(employee, EmployeeDto.class))
                .toList();

        Pageable pageable = PageRequest.of(page, size);

        int start = Math.min((int) pageable.getOffset(), allEmployees.size());
        int end = Math.min((start + pageable.getPageSize()), allEmployees.size());

        List<EmployeeDto> pageContent = allEmployees.subList(start, end);
        Page<EmployeeDto> employeePage = new PageImpl<>(pageContent, pageable, allEmployees.size());

        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", employeePage.getTotalPages());
        model.addAttribute("totalItems", employeePage.getTotalElements());

        return "employee/employees";
    }

    @GetMapping("/add")
    public String addEmployeeForm(Model model) {

        model.addAttribute("employee", new EmployeeDto());
        return "employee/newEmployee";
    }

    @PostMapping("/add-employee")
    public String saveEmployee(@Valid @ModelAttribute("employee") EmployeeDto employeeDto,
                               BindingResult bindingResult,
                               @RequestParam(required = false) String lang) {

        if (bindingResult.hasErrors()) {
            return "employee/newEmployee";
        }

        Employee employee = modelMapper.map(employeeDto, Employee.class);
        employeeService.save(employee);

        return "redirect:/employees" + (lang != null ? "?lang=" + lang : "");
    }

    @GetMapping("/edit")
    public String editOwnProfileForm(Model model, Principal principal) {
        String currentUsername = principal.getName();

        Employee employee = employeeService.getAll().stream()
                .filter(e -> e.getEmail().equals(currentUsername) || e.getName().equals(currentUsername))
                .findFirst()
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found: " + currentUsername));


        EmployeeDto employeeDto = modelMapper.map(employee, EmployeeDto.class);
        model.addAttribute("employee", employeeDto);
        return "employee/editEmployee";
    }

    @PostMapping("/edit")
    public String updateOwnProfile(@Valid @ModelAttribute("employee") EmployeeDto employeeDto,
                                   BindingResult bindingResult,
                                   @RequestParam(required = false) String lang) {
        if (bindingResult.hasErrors()) {
            return "employee/editEmployee";
        }


        Employee employee = modelMapper.map(employeeDto, Employee.class);
        employeeService.update(employee);

        String redirectUrl = "redirect:/appliances";
        if (lang != null) {
            redirectUrl += "?lang=" + lang;
        }
        return redirectUrl;
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @RequestParam(required = false) String lang) {
        List<Orders> ordersList = orderService.getAllOrders().stream()
                .filter(orders -> orders.getEmployee() != null && orders.getEmployee().getId().equals(id))
                .toList();

        if (!ordersList.isEmpty()) {
            String redirectUrl = "redirect:/employees?error=has-orders";
            if (lang != null) {
                redirectUrl += "&lang=" + lang;
            }
            return redirectUrl;
        }

        employeeService.deleteById(id);

        String redirectUrl = "redirect:/employees";
        if (lang != null) {
            redirectUrl += "?lang=" + lang;
        }
        return redirectUrl;
    }

    @PostMapping("/delete")
    public String deleteOwnProfile(Principal principal,
                                   HttpServletRequest request,
                                   HttpServletResponse response,
                                   @RequestParam(required = false) String lang) {
        String currentUsername = principal.getName();

        Employee employee = employeeService.getAll().stream()
                .filter(e -> e.getEmail().equals(currentUsername) || e.getName().equals(currentUsername))
                .findFirst()
                .orElse(null);

        if (employee != null) {
            List<Orders> ordersList = orderService.getAllOrders().stream()
                    .filter(orders -> orders.getEmployee() != null && orders.getEmployee().getId().equals(employee.getId()))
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
            redirectUrl += "?lang=" + lang;
        }
        return redirectUrl;
    }
}
package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrdersController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final ApplianceService applianceService;

    @GetMapping
    public String getAllOrders(Model model) {

        model.addAttribute("orders", orderService.getAllOrders());

        return "order/orders";
    }

    @GetMapping({"/add", "/orders/add"})
    public String addOrderFrom(@AuthenticationPrincipal UserDetails userDetails) {

        String email = userDetails.getUsername();

        Orders order = new Orders();
        order.setApproved(false);

        Optional<Employee> employeeOptional = employeeService.findByEmail(email);
        Optional<Client> clientOptional = clientService.findByEmail(email);

        if (employeeOptional.isPresent()) {
            Employee employee = employeeOptional.get();
            order.setEmployee(employee);

            if (clientOptional.isPresent()) {
                order.setClient(clientOptional.get());
            } else {

                Client newClientForEmployee = new Client();
                newClientForEmployee.setEmail(employee.getEmail());
                newClientForEmployee.setName(employee.getName());
                newClientForEmployee.setPassword(employee.getPassword());
                Client savedClient = clientService.save(newClientForEmployee);
                order.setClient(savedClient);
            }
        } else if (clientOptional.isPresent()) {

            order.setClient(clientOptional.get()) ;

            List<Employee> employeeList = employeeService.getAll();
            Employee employee = employeeList.get(ThreadLocalRandom.current().nextInt(employeeList.size()));
            order.setEmployee(employee);
        } else {
            throw new IllegalStateException("No user with " + email + "email");
        }
        orderService.create(order);
        return "redirect:/orders/" + order.getId() + "/edit" ;
    }

    @GetMapping({"/{id}/edit", "/orders/{id}/edit"})
    public String editOrderForm(@PathVariable Long id, Model model) {

        Orders order = orderService.getAllOrders().stream()
                .filter(orders -> orders.getId().equals(id))
                .findFirst().orElseThrow(() ->
                        new IllegalArgumentException("Invalid order Id: " + id));

        model.addAttribute("order", order);
        model.addAttribute("rows", order.getOrderRowSet());
        return "order/editOrder";
    }

    @GetMapping("/{id}/choice-appliance")
    public String choiceApplianceForm(@PathVariable Long id, Model model) {

        model.addAttribute("ordersId", id);

        model.addAttribute("appliances", applianceService.getAll());

        return "order/choiceAppliance";
    }

    @PostMapping("/{id}/add-into-order")
    public String addIntoOrder (@RequestParam("ordersId") Long ordersid,
                               @RequestParam("applianceId") Long applianceId,
                               @RequestParam(value = "numbers", required = false, defaultValue = "1") Long numbers) {

        Orders order = orderService.getAllOrders().stream()
                .filter(orders -> orders.getId().equals(ordersid))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid order Id: " + ordersid));

        Appliance appliance = applianceService.getAll().stream()
                .filter(appliance1 -> appliance1.getId().equals(applianceId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid appliance id: " + applianceId));

        BigDecimal amount = appliance.getPrice().multiply(BigDecimal.valueOf(numbers));

        OrderRow orderRow = new OrderRow();
        orderRow.setAppliance(appliance);
        orderRow.setNumber(numbers);
        orderRow.setAmount(amount);

        order.getOrderRowSet().add(orderRow);
        orderService.update(ordersid, order);

        return "redirect:/orders/" + ordersid + "/choice-appliance";
    }

    @GetMapping({"/{id}/approved", "/orders/{id}/approved"})
    public String approveOrder(@PathVariable Long id) {

        Orders order = orderService.getAllOrders().stream()
                .filter(orders -> orders.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid order Id: " + id));

        order.setApproved(true);
        orderService.update(id, order);

        return "redirect:/orders";
    }

    @GetMapping({"/{id}/unapproved", "/orders/{id}/unapproved"})
    public String unApproveOrder(@PathVariable Long id) {

        Orders order = orderService.getAllOrders().stream()
                .filter(orders -> orders.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid order Id: " + id));

        order.setApproved(false);
        orderService.update(id, order);

        return "redirect:/orders";
    }

    @GetMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id) {

        orderService.deleteById(id);

        return "redirect:/orders";
    }
}

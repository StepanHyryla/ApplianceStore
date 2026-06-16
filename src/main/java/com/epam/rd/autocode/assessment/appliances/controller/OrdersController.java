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
import java.util.HashSet;
import java.util.Optional;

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

    @GetMapping("/add")
    public String addOrderFrom(@AuthenticationPrincipal UserDetails userDetails) {

        String email = userDetails.getUsername();

        Orders order = new Orders();
        order.setApproved(false);
        order.setOrderRowSet(new HashSet<>());

        Optional<Client> clientOptional = clientService.getAll().stream()
                .filter(client -> client.getEmail().equalsIgnoreCase(email))
                .findFirst();

        if (clientOptional.isPresent()) {
            order.setClient(clientOptional.get());
        } else {

            Optional<Employee> employeeOptional = employeeService.getAll().stream()
                    .filter(employee -> employee.getEmail().equalsIgnoreCase(email))
                    .findFirst();
            if (employeeOptional.isPresent()) {
                order.setEmployee(employeeOptional.get());
                order.setApproved(true);
            } else {
                throw new IllegalStateException("No user with " + email + "email");
            }
        }
        orderService.create(order);
        return "redirect:/orders/edit/" + order.getId();
    }

    @GetMapping("/{id}/edit")
    public String editOrderForm(@PathVariable Long id, Model model) {

        Orders order = orderService.getAllOrders().stream()
                .filter(orders -> orders.getId().equals(id))
                .findFirst().orElseThrow(() ->
                        new IllegalArgumentException("Invalid order Id: " + id));

        model.addAttribute("order", order);
        model.addAttribute("appliances", applianceService.getAll());
        model.addAttribute("newRow", new OrderRow());
        return "order/editOrder";
    }

    @PostMapping("/{id}/edit/addRow")
    public String addRowToOrder(@PathVariable Long id,
                                @RequestParam("applianceId") Long applianceId,
                                @RequestParam("number") Long number) {

        Orders order = orderService.getAllOrders().stream()
                .filter(orders -> orders.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid order Id: " + id));

        Appliance appliance = applianceService.getAll().stream()
                .filter(appliance1 -> appliance1.getId().equals(applianceId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid appliance id: " + applianceId));

        BigDecimal amount = appliance.getPrice().multiply(BigDecimal.valueOf(number));

        OrderRow orderRow = new OrderRow();
        orderRow.setAppliance(appliance);
        orderRow.setNumber(number);
        orderRow.setAmount(amount);

        order.getOrderRowSet().add(orderRow);
        orderService.update(id, order);

        return "redirect:/orders/edit/" + id;
    }

    @GetMapping("/{id}/approve")
    public String approveOrder(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails) {

        Orders order = orderService.getAllOrders().stream()
                .filter(orders -> orders.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid order Id: " + id));

        String email = userDetails.getUsername();

        Optional<Employee> employeeOptional = employeeService.getAll().stream()
                .filter(employee -> employee.getEmail().equalsIgnoreCase(email))
                .findFirst();

        if (employeeOptional.isPresent()) {
            order.setEmployee(employeeOptional.get());
        }

        order.setApproved(true);
        orderService.update(id, order);

        return "redirect:/orders";
    }

    @GetMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id) {

        orderService.deleteById(id);

        return "redirect:/orders";
    }
}

package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.OrdersDto;
import com.epam.rd.autocode.assessment.appliances.exception.ApplianceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderAccessDeniedException;
import com.epam.rd.autocode.assessment.appliances.exception.OrderNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.service.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
    private final ModelMapper modelMapper;

    @GetMapping
    public String getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        List<Orders> ordersList = orderService.getAllOrders();
        List<OrdersDto> filteredOrders = ordersList.stream()
                .filter(orders -> orders.getApproved() || (orders.getOrderRowSet() != null && !orders.getOrderRowSet().isEmpty()))
                .map(order -> modelMapper.map(order, OrdersDto.class))
                .toList();

        Pageable pageable = PageRequest.of(page, size);

        int start = Math.min((int) pageable.getOffset(), filteredOrders.size());
        int end = Math.min((start + pageable.getPageSize()), filteredOrders.size());

        List<OrdersDto> pageContent = filteredOrders.subList(start, end);
        Page<OrdersDto> ordersPage = new PageImpl<>(pageContent, pageable, filteredOrders.size());

        model.addAttribute("orders", ordersPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", ordersPage.getTotalPages());
        model.addAttribute("totalItems", ordersPage.getTotalElements());

        return "order/orders";
    }

    @GetMapping("/add")
    public String addOrderFrom(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam(required = false) String lang) {
        String email = userDetails.getUsername();
        Optional<Client> clientOptional = clientService.findByEmail(email);

        if (clientOptional.isEmpty()) {
            throw new OrderAccessDeniedException("Only clients are allowed to create orders. " + email + " not a client");
        }

        Orders order = new Orders();
        order.setApproved(false);
        order.setClient(clientOptional.get());

        List<Employee> employeeList = employeeService.getAll();
        if (!employeeList.isEmpty()) {
            Employee employee = employeeList.get(ThreadLocalRandom.current().nextInt(employeeList.size()));
            order.setEmployee(employee);
        }

        orderService.create(order);
        return "redirect:/orders/" + order.getId() + "/edit" + (lang != null ? "?lang=" + lang : "");
    }

    @GetMapping("/{id}/edit")
    public String editOrderForm(@PathVariable Long id, Model model) {
        Orders order = orderService.getAllOrders().stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new OrderNotFoundException("Invalid order Id: " + id));

        OrdersDto ordersDto = modelMapper.map(order, OrdersDto.class);
        model.addAttribute("order", ordersDto);
        model.addAttribute("rows", ordersDto.getOrderRowSet());
        return "order/editOrder";
    }

    @GetMapping("/{id}/choice-appliance")
    public String choiceApplianceForm(@PathVariable Long id, Model model) {
        model.addAttribute("ordersId", id);
        model.addAttribute("appliances", applianceService.getAll());
        return "order/choiceAppliance";
    }

    @PostMapping("/{id}/add-into-order")
    public String addIntoOrder(@RequestParam("ordersId") Long ordersid,
                               @RequestParam("applianceId") Long applianceId,
                               @RequestParam(value = "numbers", required = false, defaultValue = "1") Long numbers,
                               @RequestParam(required = false) String lang) {
        Orders order = orderService.getAllOrders().stream()
                .filter(o -> o.getId().equals(ordersid))
                .findFirst()
                .orElseThrow(() -> new OrderNotFoundException("Invalid order Id: " + ordersid));

        Appliance appliance = applianceService.getAll().stream()
                .filter(a -> a.getId().equals(applianceId))
                .findFirst()
                .orElseThrow(() -> new ApplianceNotFoundException("Invalid appliance id: " + applianceId));

        BigDecimal amount = appliance.getPrice().multiply(BigDecimal.valueOf(numbers));


        OrderRow orderRow = new OrderRow();
        orderRow.setAppliance(appliance);
        orderRow.setNumber(numbers);
        orderRow.setAmount(amount);

        order.getOrderRowSet().add(orderRow);
        orderService.update(ordersid, order);

        return "redirect:/orders/" + ordersid + "/choice-appliance" + (lang != null ? "?lang=" + lang : "");
    }

    @GetMapping("/{orderId}/delete-row/{rowId}")
    public String deleteRowFromOrder(@PathVariable Long orderId,
                                     @PathVariable Long rowId,
                                     @RequestParam(required = false) String lang) {
        Orders order = orderService.getAllOrders().stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst()
                .orElseThrow(() -> new OrderNotFoundException("Invalid order id: " + orderId));

        order.getOrderRowSet().removeIf(row -> row.getId() != null && row.getId().equals(rowId));
        orderService.update(orderId, order);

        return "redirect:/orders/" + orderId + "/edit" + (lang != null ? "?lang=" + lang : "");
    }

    @GetMapping("/{id}/approved")
    public String approveOrder(@PathVariable Long id, @RequestParam(required = false) String lang) {
        Orders order = orderService.getAllOrders().stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new OrderNotFoundException("Invalid order Id: " + id));

        order.setApproved(true);
        orderService.update(id, order);
        return "redirect:/orders" + (lang != null ? "?lang=" + lang : "");
    }

    @GetMapping("/{id}/unapproved")
    public String unApproveOrder(@PathVariable Long id, @RequestParam(required = false) String lang) {
        Orders order = orderService.getAllOrders().stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new OrderNotFoundException("Invalid order Id: " + id));

        order.setApproved(false);
        orderService.update(id, order);
        return "redirect:/orders" + (lang != null ? "?lang=" + lang : "");
    }

    @GetMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id, @RequestParam(required = false) String lang) {
        orderService.deleteById(id);
        return "redirect:/orders" + (lang != null ? "?lang=" + lang : "");
    }
}
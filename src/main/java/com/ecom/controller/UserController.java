package com.ecom.controller;

import java.security.Principal;

import java.util.Collections;
import java.util.List;
import java.util.UUID;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecom.model.Cart;
import com.ecom.model.Category;
import com.ecom.model.OrderRequest;
import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.repository.ProductOrderRepo;
import com.ecom.service.CartService;
import com.ecom.service.CategoryService;
import com.ecom.service.OrderService;
import com.ecom.service.UserService;
import com.ecom.util.CommonUtil;
import com.ecom.util.OrderStatus;


import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

	/*
	 * private UserService userS = null;
	 * 
	 * public UserController( UserService s) { this.userS=s; }
	 */

	@Autowired
	private UserService userService;

	@Autowired
	private CategoryService catService;

	@Autowired
	private CartService cartService;

	@Autowired
	private OrderService orderService;

	@Autowired
	CommonUtil commonUtil;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	ProductOrderRepo orderRepo;

	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			// This is for to count how many product select by user
			Integer countCart = cartService.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
		}

		List<Category> allActiveCategory = catService.getAllActiveCategory();
		m.addAttribute("categorys", allActiveCategory);
	}

	@GetMapping("/")
	public String home() {
		return "user/home";

	}

	@GetMapping("/addCart")
	public String addToCart(@RequestParam Integer pid, @RequestParam Integer uid, HttpSession session) {
		Cart saveCart = cartService.saveCart(pid, uid);
		if (ObjectUtils.isEmpty(saveCart)) {
			session.setAttribute("errorMsg", "Product add to cart failed");
		} else {
			session.setAttribute("succMsg", "Product successfully added to cart ");
		}
		return "redirect:/product/" + pid;

	}

	@GetMapping("/cart")
	public String loadCartPage(Principal p, Model m) {

		UserDtls user = commonUtil.getLoggedInUserDetails(p);
		List<Cart> carts = cartService.getCartByUser(user.getId());
		m.addAttribute("carts", carts);

		if (carts.size() > 0) {
			Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			m.addAttribute("totalOrderPrice", totalOrderPrice);
		}

		return "user/cart";
	}

	@GetMapping("/cartQuantityUpdate")
	public String updateCartQuantity(@RequestParam String sy, @RequestParam Integer cid) {

		cartService.updateQuantity(sy, cid);
		return "redirect:/user/cart";
	}

	@GetMapping("/cartDelete/{cartId}")
	public String deleteCartItem(@PathVariable("cartId") Integer cartId, HttpSession session) {
		try {
			cartService.deleteCartItem(cartId);
			session.setAttribute("succMsg", "Item removed from cart successfully!");
		} catch (Exception e) {
			session.setAttribute("errorMsg", "Failed to remove item from cart.");
		}
		return "redirect:/user/cart";
	}

	@GetMapping("/orders")
	public String orderPage(Principal p, Model m) {
		UserDtls user = commonUtil.getLoggedInUserDetails(p);
		List<Cart> carts = cartService.getCartByUser(user.getId());
		m.addAttribute("carts", carts);

		if (carts.size() > 0) {
			Double OrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice() + 250 + 100;
			m.addAttribute("orderPrice", OrderPrice);
			m.addAttribute("totalOrderPrice", totalOrderPrice);
		}
		return "/user/order";
	}

	// here need eSewa Merchant ID and Secret Key
	// private static final String MERCHANT_ID = "EPAYTEST";
	// private static final String SECRET_KEY = "8gBm/:&EnhH.1/q";

	@GetMapping("/esewaForm")
	public String esewaPage() {
		return "/user/esewaForm";
	}

	@GetMapping("PaymentWay")
	public String esewaForm() {
		return "user/esewaForm";
	}

	@PostMapping("/save_orders")
	public String saveOrder(@ModelAttribute OrderRequest request, Principal p, Model model,
			RedirectAttributes redirectAttributes) throws Exception {

		// If Cash On Delivery (COD)
		if ("COD".equals(request.getPaymentType())) {
			UserDtls user = commonUtil.getLoggedInUserDetails(p);
			orderService.saveOrder(user.getId(), request);
			return "redirect:/user/success";
		}

		// If Online Payment is selected
		if ("ONLINE".equals(request.getPaymentType())) {
			// Temporarily save the order with payment status 'pending'
			String transactionUUID = UUID.randomUUID().toString();
			request.setPaymentStatus("PENDING"); // Assuming OrderRequest has a paymentStatus field
			request.setTransactionUUID(transactionUUID); // Add a transaction UUID field to OrderRequest

			UserDtls user = commonUtil.getLoggedInUserDetails(p);
			orderService.saveOrder(user.getId(), request); // Save order with pending status and transaction UUID

			redirectAttributes.addFlashAttribute("transactionUUID", transactionUUID);
			redirectAttributes.addFlashAttribute("productCode", "EPAYTEST");
			redirectAttributes.addFlashAttribute("amount", request.getAmount());
			redirectAttributes.addFlashAttribute("totalAmount", request.getTotalAmount());
			redirectAttributes.addFlashAttribute("taxAmount", 0.0);
			redirectAttributes.addFlashAttribute("successUrl",
				    "http://localhost:8080/user/success");

			redirectAttributes.addFlashAttribute("failureUrl", "http://localhost:8080/user/cart");

			return "redirect:/user/PaymentWay";
		}

		return "redirect:/user/success";

	}

	

	@GetMapping("/success")
	public String successPage() {
		return "/user/success";
	}

	@GetMapping("/onlinePaymentSuccessPage")
	public String succOnline() {
		return "/user/onlineSuccess";
	}

	@GetMapping("/onlineSuccess/{transactionUUID}")
	public String onlineSuccessPage(@PathVariable("transactionUUID") String transactionUUID, Principal principal)
			throws Exception {
		// Log the payment success callback
		System.out.println("Payment Success Callback hit for transactionUUID: " + transactionUUID);

		// Validate user session
		UserDtls user = commonUtil.getLoggedInUserDetails(principal);
		if (user == null) {
			System.out.println("User session expired. Redirecting to login.");
			return "redirect:/login"; // Redirect to login if session is expired
		}

		// Find the order using the transactionUUID
		List<ProductOrder> orders = orderService.findOrdersByTransactionUUID(transactionUUID);
		if (orders == null || orders.isEmpty()) {
			System.out.println("No orders found for transactionUUID: " + transactionUUID);
			return "redirect:/user/cart"; // Redirect to cart if no orders are found
		}

		// Update the payment status for all orders associated with the transactionUUID
		for (ProductOrder order : orders) {
			order.setPaymentStatus("COMPLETED");
			order.setStatus("Packing"); // Optional: Update the order status to 'CONFIRMED'
			orderService.updateOrder(order);
		}

		// Redirect to the success page
		return "redirect:/user/onlinePaymentSuccessPage";
	}

	@GetMapping("/userOrders")
	public String myOrder(Model m, Principal p) {
		UserDtls loginUser = commonUtil.getLoggedInUserDetails(p);

		List<ProductOrder> orders = orderService.getOrdersByUser(loginUser.getId());

		m.addAttribute("orders", orders);
		return "/user/my_orders";
	}

	@GetMapping("/update-status")
	public String updateOrderStatus(@RequestParam Integer id, @RequestParam Integer st, HttpSession session) {

		OrderStatus[] values = OrderStatus.values();
		String status = null;

		for (OrderStatus orderSt : values) {
			if (orderSt.getId().equals(st)) {
				status = orderSt.getName();
			}
		}
		ProductOrder updateOrder = orderService.updateOrderStatus(id, status);

		// When customer cancel the order then cancel message send in mail
		try {
			commonUtil.sendMailForProductOrders(Collections.singletonList(updateOrder), status);

		} catch (Exception e) {
			e.printStackTrace();
		}

		if (!ObjectUtils.isEmpty(updateOrder)) {
			session.setAttribute("succMsg", "Status Updated");
		} else {
			session.setAttribute("errorMsg", "Status not updated");
		}
		return "redirect:/user/userOrders";
	}

	@GetMapping("/profile")
	public String profile() {

		return "/user/profile";
	}

	@PostMapping("/update-profile")
	public String updateUserProfile(@ModelAttribute UserDtls user, @RequestParam MultipartFile image,
			HttpSession session) {

		UserDtls updateUserProfile = userService.updateUserProfile(user, image);

		if (!ObjectUtils.isEmpty(updateUserProfile)) {
			session.setAttribute("succMsg", "Profile update Successfull");

		} else {
			session.setAttribute("succMsg", "Profile is not update");
		}

		return "redirect:/user/profile";
	}

	@PostMapping("/change-password")
	public String changePassword(@RequestParam String newPassword, @RequestParam String currentPassword, Principal p,
			HttpSession session) {

		UserDtls loggedInUserDetails = commonUtil.getLoggedInUserDetails(p);

		Boolean matches = passwordEncoder.matches(currentPassword, loggedInUserDetails.getPassword());

		if (matches) {
			String encodePassword = passwordEncoder.encode(newPassword);
			loggedInUserDetails.setPassword(encodePassword);
			UserDtls updateUser = userService.updateUser(loggedInUserDetails);
			if (ObjectUtils.isEmpty(updateUser)) {
				session.setAttribute("errorMsg", "Password not change try again..");

			} else {
				session.setAttribute("succMsg", "Password change successfully");
			}

		} else {
			session.setAttribute("errorMsg", "Current Password is Incorrect");
		}
		return "redirect:/user/profile";
	}

	// Here for delete the orders of users if they cancelled

	@GetMapping("/deleteOrder")
	public String deleteOrders(@RequestParam Integer id, @RequestParam Integer st, HttpSession session) {

		OrderStatus[] values = OrderStatus.values();
		String status = null;

		for (OrderStatus orderSt : values) {
			if (orderSt.getId().equals(st)) {
				status = orderSt.getName();
				break;
			}
		}

		// Check if the status is "Delivered" or "Cancelled" before deleting
		if ("Delivered".equals(status) || "Cancelled".equals(status)) {
			boolean isDeleted = orderService.deleteOrderById(id); // Assuming `orderService` is a service to delete
																	// orders

			if (isDeleted) {
				session.setAttribute("succMsg", "Order deleted successfully!");
			} else {
				session.setAttribute("error", "Failed to delete order.");
			}
		} else {
			session.setAttribute("errorMsg", "Order cannot be deleted. Status must be 'Delivered' or 'Cancelled'.");
		}

		return "redirect:/user/userOrders"; // Redirect to the orders page
	}

}

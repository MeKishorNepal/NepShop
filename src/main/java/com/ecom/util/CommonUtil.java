package com.ecom.util;

import java.io.UnsupportedEncodingException;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.service.UserService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;

@Component   //for making bean of it
public class CommonUtil {
	
	@Autowired
	private  JavaMailSender mailSender;
	
	@Autowired
	private UserService userService;
	
	public  Boolean sendMail(String url,String reciepentemail) throws UnsupportedEncodingException, MessagingException {
		
		
		//code for mail sending process
		MimeMessage message=mailSender.createMimeMessage();
		MimeMessageHelper helper=new MimeMessageHelper(message);
		
		helper.setFrom("nepalkishor21@gmail.com","Shooping Cart");
		helper.setTo(reciepentemail);
		
		
		String content="<p>Dear </p>" +"<p>You have requested to reset your password</p>"
		                +"<p> Please Click the link below to change your password:</p>"+"<p> <a href=\""+ url
		                + "\"><b>Change my password</b></a></p>";
		
		
		helper.setSubject("Password Reset");
		helper.setText(content,true);
		
		mailSender.send(message);
		return true;
		
	
	}
	
	
	
	
//getting url and replace its servlet path
	public static String generateUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        String contextPath = request.getContextPath();

        return scheme + "://" + serverName + ":" + serverPort + contextPath + "/";
    }
	

	
	
	//mail sending when customer book a order
	
	public Boolean sendMailForProductOrders(List<ProductOrder> orders, String status) throws Exception {
	    String msg = "<b>Dear [[Name]]</b><br>" +
	            "<p>Thank you for visiting our site. Your order <b>[[orderStatus]]</b>.</p>" +
	            "<p><b>Product Details:</b></p>";

	    StringBuilder productDetails = new StringBuilder();

	    for (ProductOrder order : orders) {
	        productDetails.append("<p>Name: ")
	                .append(order.getProduct().getTitle())
	                .append("<br>Category: ")
	                .append(order.getProduct().getCategory())
	                .append("<br>Quantity: ")
	                .append(order.getQuantity())
	                .append("<br>Price: ")
	                .append(order.getPrice())
	                .append("<br>Payment Type: ")
	                .append(order.getPaymentType())
	                .append("</p><hr>");
	    }

	    msg = msg.replace("[[Name]]", orders.get(0).getOrderAddress().getFirstName());
	    msg = msg.replace("[[orderStatus]]", status);
	    msg += productDetails.toString();

	    MimeMessage message = mailSender.createMimeMessage();
	    MimeMessageHelper helper = new MimeMessageHelper(message);

	    helper.setFrom("nepalkishor21@gmail.com", "Shopping Cart");
	    helper.setTo(orders.get(0).getOrderAddress().getEmail());
	    helper.setSubject("Product Ordered Status");
	    helper.setText(msg, true);

	    mailSender.send(message);
	    return true;
	}

	
	public UserDtls getLoggedInUserDetails(Principal p) {
		String email=p.getName();
		UserDtls userDtls=userService.getUserByEmail(email);
		return userDtls;
	}
} 
<%@ page contentType="text/html;charset=UTF-8" %>
<%
if(session.getAttribute("userEmail") == null){
    response.sendRedirect("login.jsp");
    return;
}
%>

<html>
<head>
    <title>Checkout</title>

    <style>
        body {
            margin: 0;
            font-family: 'Segoe UI', sans-serif;
            background: linear-gradient(135deg, #74ebd5, #acb6e5);
            animation: fadeIn 0.8s ease-in-out;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .checkout-box {
            width: 420px;
            margin: 70px auto;
            padding: 25px;
            background: rgba(255,255,255,0.92);
            backdrop-filter: blur(10px);
            border-radius: 16px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
            animation: slideUp 0.7s ease;
        }

        @keyframes slideUp {
            from { opacity: 0; transform: translateY(40px); }
            to { opacity: 1; transform: translateY(0); }
        }

        h2 {
            text-align: center;
            margin-bottom: 20px;
            color: #333;
        }

        input, select {
            width: 100%;
            padding: 12px;
            margin: 10px 0;
            border: 1px solid #ddd;
            border-radius: 10px;
            font-size: 14px;
            transition: 0.3s;
        }

        input:focus, select:focus {
            border-color: #4facfe;
            outline: none;
            box-shadow: 0 0 8px rgba(79,172,254,0.4);
            transform: scale(1.02);
        }

        .btn {
            width: 100%;
            padding: 12px;
            margin-top: 15px;
            background: linear-gradient(45deg, #ff4d4d, #ff1a1a);
            color: white;
            border: none;
            border-radius: 10px;
            font-size: 16px;
            cursor: pointer;
            transition: 0.3s;
            box-shadow: 0 5px 15px rgba(255,0,0,0.3);
        }

        .btn:hover {
            transform: translateY(-2px) scale(1.02);
            box-shadow: 0 8px 20px rgba(255,0,0,0.4);
        }

        .btn:active {
            transform: scale(0.98);
        }
    </style>
</head>

<body>

<div class="checkout-box">

    <h2>🛒 Checkout</h2>

    <form action="orderSuccess.jsp" method="post">

        <input type="text" name="name" placeholder="Full Name" required>

        <input type="text" name="address" placeholder="Address" required>

        <input type="text" name="phone" placeholder="Phone Number" required>

        <select name="paymentMethod" required>
            <option value="">Select Payment</option>
            <option value="COD">Cash on Delivery</option>
            <option value="UPI">UPI</option>
            <option value="Card">Card</option>
        </select>

        <button type="submit" class="btn">
            Place Order
        </button>

    </form>

</div>

</body>
</html>
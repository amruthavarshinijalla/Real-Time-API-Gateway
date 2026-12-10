
package dev.gatewaydemo.gateway;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String home() {

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Real-Time API Gateway</title>

                    <meta name="viewport"
                          content="width=device-width, initial-scale=1.0">

                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            background: #f1f5f9;
                            margin: 0;
                            padding: 40px 20px;
                            text-align: center;
                        }

                        .container {
                            background: white;
                            max-width: 700px;
                            margin: auto;
                            padding: 35px;
                            border-radius: 15px;
                            box-shadow: 0 4px 15px
                                        rgba(0,0,0,0.1);
                        }

                        h1 {
                            color: #1e40af;
                        }

                        .status {
                            color: green;
                            font-weight: bold;
                        }

                        .features {
                            color: #475569;
                            line-height: 2;
                        }

                        a {
                            display: inline-block;
                            margin: 8px;
                            padding: 12px 20px;
                            background: #2563eb;
                            color: white;
                            text-decoration: none;
                            border-radius: 7px;
                        }

                        a:hover {
                            background: #1e40af;
                        }

                        footer {
                            margin-top: 30px;
                            color: #64748b;
                        }
                    </style>
                </head>

                <body>

                    <div class="container">

                        <h1>Real-Time API Gateway</h1>

                        <p class="status">
                            ● API Gateway is Running
                        </p>

                        <p>
                            A centralized API Gateway with
                            load balancing, rate limiting,
                            circuit breaker and monitoring.
                        </p>

                        <h3>Project Features</h3>

                        <div class="features">
                            Load Balancing<br>
                            Rate Limiting<br>
                            Circuit Breaker<br>
                            API Monitoring
                        </div>

                        <h3>Available APIs</h3>

                        <a href="/api/users">Users API</a>

                        <a href="/api/products">Products API</a>

                        <a href="/api/orders">Orders API</a>

                        <h3>Project Dashboard</h3>

                        <a href="https://api-gateway-dashboard-hjj1.onrender.com"
                           target="_blank">
                            Open Dashboard
                        </a>

                        <footer>
                            Real-Time API Gateway Project
                        </footer>

                    </div>

                </body>
                </html>
                """;
    }
}

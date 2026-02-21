output "api_url" {
  value = aws_apigatewayv2_api.api.api_endpoint
}

output "webhook_url" {
  value = "${aws_apigatewayv2_api.api.api_endpoint}/webhook"
}

output "sqs_queue_url" {
  value = aws_sqs_queue.webhook_queue.url
}
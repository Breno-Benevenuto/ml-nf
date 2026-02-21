
//SQS

resource "aws_sqs_queue" "webhook_queue" {
  name                      = "${var.project_name}-${var.environment}-queue"
  visibility_timeout_seconds = 60
  message_retention_seconds  = 345600

  tags = {
    Project = var.project_name
    Env     = var.environment
  }
}


//LAMBDA

resource "aws_lambda_function" "webhook_lambda" {
  function_name = "${var.project_name}-${var.environment}-lambda"
  role          = aws_iam_role.lambda_role.arn
  handler = "com.bb.lamda_WebhookHandler.WebhookHandler::handleRequest"
  runtime = "java17"
  filename         = "build/lamda-WebhookHandler-0.0.1-SNAPSHOT.jar"
  source_code_hash = filebase64sha256("build/lamda-WebhookHandler-0.0.1-SNAPSHOT.jar")

  timeout = 30
  memory_size = 1024

  environment {
    variables = {
      QUEUE_URL = aws_sqs_queue.webhook_queue.url
    }
  }

  tags = {
    Project = var.project_name
    Env     = var.environment
  }
}

//API Gateway HTTP

resource "aws_apigatewayv2_api" "api" {
  name          = "${var.project_name}-${var.environment}-api"
  protocol_type = "HTTP"
}

//Integração API → Lambda

resource "aws_apigatewayv2_integration" "lambda_integration" {
  api_id                 = aws_apigatewayv2_api.api.id
  integration_type       = "AWS_PROXY"
  integration_uri        = aws_lambda_function.webhook_lambda.invoke_arn
  payload_format_version = "2.0"
}

//Rota POST (Webhook Mercado Livre)

resource "aws_apigatewayv2_route" "webhook_route" {
  api_id    = aws_apigatewayv2_api.api.id
  route_key = "POST /webhook"
  target    = "integrations/${aws_apigatewayv2_integration.lambda_integration.id}"
}

//Stage

resource "aws_apigatewayv2_stage" "default" {
  api_id      = aws_apigatewayv2_api.api.id
  name        = "$default"
  auto_deploy = true
}

//Permitir API chamar Lambda

resource "aws_lambda_permission" "apigw_permission" {
  statement_id  = "AllowAPIGatewayInvoke"
  action        = "lambda:InvokeFunction"
  function_name = aws_lambda_function.webhook_lambda.function_name
  principal     = "apigateway.amazonaws.com"
}
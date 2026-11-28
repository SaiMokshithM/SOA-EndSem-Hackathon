########################################################
#  Outputs – shown after terraform apply
########################################################

output "ec2_public_ip" {
  description = "Public IP of the EC2 instance"
  value       = aws_instance.app.public_ip
}

output "ec2_public_dns" {
  description = "Public DNS of the EC2 instance"
  value       = aws_instance.app.public_dns
}

output "rds_endpoint" {
  description = "RDS PostgreSQL endpoint (host only, port 5432)"
  value       = aws_db_instance.postgres.address
}

output "frontend_url" {
  description = "Frontend URL"
  value       = "http://${aws_instance.app.public_ip}:3000"
}

output "api_gateway_url" {
  description = "API Gateway URL"
  value       = "http://${aws_instance.app.public_ip}:8000"
}

output "eureka_dashboard" {
  description = "Eureka dashboard URL"
  value       = "http://${aws_instance.app.public_ip}:9000"
}

output "ssh_command" {
  description = "SSH command to connect to EC2"
  value       = "ssh -i C:/Users/saimo/.ssh/id_rsa ubuntu@${aws_instance.app.public_ip}"
}

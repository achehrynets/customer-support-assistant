# AWS Firewall Configuration Guide

## Overview

AWS provides multiple layers of firewall protection through Security Groups and Network Access Control Lists (NACLs). This guide covers the essential steps to configure firewall rules in AWS.

## Security Groups

Security Groups act as virtual firewalls for your EC2 instances, controlling inbound and outbound traffic at the instance level.

### Creating a Security Group

1. **Navigate to EC2 Dashboard**
    - Open the AWS Management Console
    - Go to EC2 > Network & Security > Security Groups

2. **Create Security Group**
    - Click "Create security group"
    - Enter a name and description
    - Select the appropriate VPC

3. **Configure Inbound Rules**
    - Click "Add rule"
    - Select the type (HTTP, HTTPS, SSH, Custom TCP, etc.)
    - Specify the port range
    - Define the source (IP address, CIDR block, or another security group)

4. **Configure Outbound Rules**
    - By default, all outbound traffic is allowed
    - Modify rules if you need to restrict outbound traffic

### Common Security Group Rules

| Type | Protocol | Port Range | Source | Description |
|------|----------|------------|--------|-------------|
| SSH | TCP | 22 | Your IP | Remote access |
| HTTP | TCP | 80 | 0.0.0.0/0 | Web traffic |
| HTTPS | TCP | 443 | 0.0.0.0/0 | Secure web traffic |
| Custom TCP | TCP | 8080 | 0.0.0.0/0 | Application port |

## Network Access Control Lists (NACLs)

NACLs provide an additional layer of security at the subnet level.

### Configuring NACLs

1. **Navigate to VPC Dashboard**
    - Go to VPC > Security > Network ACLs

2. **Create or Modify NACL**
    - Select "Create network ACL" or edit existing
    - Associate with appropriate subnets

3. **Add Inbound Rules**
    - Rule number (lower numbers are evaluated first)
    - Type or protocol
    - Port range
    - Source IP range
    - Allow or Deny

4. **Add Outbound Rules**
    - Configure similar to inbound rules
    - Remember to allow return traffic

### Key Differences: Security Groups vs NACLs

| Feature | Security Groups | NACLs |
|---------|----------------|-------|
| Level | Instance | Subnet |
| Rules | Allow only | Allow and Deny |
| State | Stateful | Stateless |
| Order | All rules evaluated | Rules evaluated in order |

## AWS WAF (Web Application Firewall)

For application-level protection, use AWS WAF with CloudFront, Application Load Balancer, or API Gateway.

### Setting Up AWS WAF

1. **Create Web ACL**
    - Navigate to AWS WAF & Shield
    - Click "Create web ACL"
    - Name your web ACL and select resource type

2. **Add Rules**
    - Rate-based rules (limit requests)
    - IP set rules (block/allow specific IPs)
    - Managed rule groups (AWS or third-party)
    - Custom rules (SQL injection, XSS protection)

3. **Associate Resources**
    - Attach to CloudFront distribution or ALB
    - Configure logging for monitoring

## Best Practices

1. **Principle of Least Privilege**
    - Only open necessary ports
    - Restrict source IPs when possible
    - Use specific CIDR blocks instead of 0.0.0.0/0

2. **Layered Security**
    - Use both Security Groups and NACLs
    - Implement AWS WAF for web applications
    - Enable VPC Flow Logs for monitoring

3. **Regular Audits**
    - Review security group rules periodically
    - Remove unused rules and security groups
    - Use AWS Config for compliance checking

4. **Use Security Group References**
    - Reference other security groups instead of IP addresses
    - Improves manageability and security

5. **Enable Logging**
    - Enable VPC Flow Logs
    - Configure AWS WAF logging
    - Use CloudWatch for monitoring and alerts

## Example: Securing a Web Application

```text
Security Group: web-app-sg
Inbound Rules:
- HTTP (80) from 0.0.0.0/0
- HTTPS (443) from 0.0.0.0/0
- SSH (22) from your-admin-ip/32

Security Group: database-sg
Inbound Rules:
- PostgreSQL (5432) from web-app-sg
- SSH (22) from your-admin-ip/32

Outbound Rules (both):
- All traffic to 0.0.0.0/0

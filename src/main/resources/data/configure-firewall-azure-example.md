# Azure Firewall Configuration Guide

## Overview

Azure provides multiple firewall solutions to protect your cloud resources: Network Security Groups (NSGs), Azure Firewall, and Application Gateway with Web Application Firewall (WAF). This guide covers configuration steps for each.

## Network Security Groups (NSGs)

NSGs are the primary method for filtering network traffic to and from Azure resources in a virtual network.

### Creating a Network Security Group

1. **Navigate to Azure Portal**
    - Open the Azure Portal
    - Search for "Network security groups"
    - Click "Create"

2. **Configure Basic Settings**
    - Select subscription and resource group
    - Enter NSG name
    - Choose region
    - Click "Review + create"

3. **Add Inbound Security Rules**
    - Select your NSG
    - Go to Settings > Inbound security rules
    - Click "Add"
    - Configure rule parameters

4. **Add Outbound Security Rules**
    - Go to Settings > Outbound security rules
    - Click "Add"
    - Configure rule parameters

### NSG Rule Configuration

| Parameter | Description | Example |
|-----------|-------------|---------|
| Source | IP address or service tag | Internet, VirtualNetwork, 10.0.0.0/24 |
| Source port ranges | Port or range | \*, 80, 8000-8080 |
| Destination | IP address or service tag | VirtualNetwork, 192.168.1.0/24 |
| Destination port ranges | Port or range | 443, 3389 |
| Protocol | TCP, UDP, ICMP, Any | TCP |
| Action | Allow or Deny | Allow |
| Priority | 100-4096 (lower = higher priority) | 100 |

### Common NSG Rules

```text
Rule: Allow-HTTP
- Priority: 100
- Source: Internet
- Source ports: *
- Destination: VirtualNetwork
- Destination ports: 80
- Protocol: TCP
- Action: Allow

Rule: Allow-HTTPS
- Priority: 110
- Source: Internet
- Source ports: *
- Destination: VirtualNetwork
- Destination ports: 443
- Protocol: TCP
- Action: Allow

Rule: Allow-RDP
- Priority: 120
- Source: Your-IP-Address
- Source ports: *
- Destination: VirtualNetwork
- Destination ports: 3389
- Protocol: TCP
- Action: Allow

Rule: Deny-All-Inbound
- Priority: 4096
- Source: *
- Source ports: *
- Destination: *
- Destination ports: *
- Protocol: Any
- Action: Deny

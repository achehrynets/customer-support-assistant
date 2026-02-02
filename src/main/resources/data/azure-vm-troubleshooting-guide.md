# Azure VM Connectivity Troubleshooting Guide

## Quick Diagnostic Steps

### 1. Verify VM Status
- Check both VMs are **Running** in Azure Portal
- Note private IP addresses of both VMs
- Confirm NICs are attached and enabled

### 2. Check Network Security Groups (NSGs)

**View Effective Security Rules:**
- VM > Networking > Effective security rules
- Verify inbound rules allow traffic from source IP
- Check for blocking deny rules

**Common NSG Issues:**
- Missing allow rule for required port
- Deny rule with higher priority
- NSG conflicts at subnet and NIC levels

### 3. Test with Network Watcher

**Connection Troubleshoot:**
```text
Network Watcher > Connection troubleshoot
- Source: VM1
- Destination: VM2 Private IP
- Port: Required port (22, 3389, etc.)
- Click "Check"
```
IP Flow Verify:
```text
Network Watcher > IP flow verify
- VM: Source VM
- Destination IP: Target VM IP
- Port: Required port
- Protocol: TCP/UDP
```
### 4. Review Routing
- Check Virtual Network > Subnets > Route tables
- Ensure routes exist between subnets
- Look for User Defined Routes (UDRs) redirecting traffic
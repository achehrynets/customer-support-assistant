# What is DNS?

**DNS (Domain Name System)** is often called the "phonebook of the internet." It translates human-readable domain names (like `www.example.com`) into IP addresses (like `192.0.2.1`) that computers use to identify each other on the network.

## How DNS Works

1. **User Request**: You type a domain name in your browser
2. **DNS Query**: Your computer sends a query to a DNS resolver
3. **DNS Lookup**: The resolver searches DNS servers to find the IP address
4. **Response**: The IP address is returned to your browser
5. **Connection**: Your browser connects to the web server using the IP address

## Key Components

- **DNS Resolver**: Receives queries from client machines
- **Root Servers**: The first step in translating domain names to IP addresses
- **TLD Servers**: Handle top-level domains (.com, .org, .net)
- **Authoritative Name Servers**: Provide the final IP address

## Common DNS Record Types

- **A Record**: Maps domain to IPv4 address
- **AAAA Record**: Maps domain to IPv6 address
- **CNAME**: Creates an alias for another domain
- **MX**: Specifies mail servers for the domain
- **TXT**: Stores text information

## Why DNS Matters

- Makes the internet user-friendly (no need to remember IP addresses)
- Enables load balancing and redundancy
- Supports email routing
- Provides security features (DNSSEC)

## Example

When you visit `google.com`, DNS translates it to an IP like `172.217.164.46`, allowing your browser to connect to Google's servers.

# Credit Debit Card Payment
API Service

Technical Specification Document

Version:

1.3 - 20 October 2025

Classification:

CONFIDENTIAL - EXTERNAL USE ONLY

PT. CASHLEZ WORLDWIDE INDONESIA Tbk

Gedung Atria @Sudirman, Lantai 23

Jl. Jendral Sudirman No Kav 33A Kelurahan Karet Tengsin, Kecamatan Tanah Abang, Jakarta Pusat, 10220 – Indonesia

+62 813-8080-7899

www.cashlez.com

# Table of Contents

1. Introduction 5
2. Purpose 5
3. Integration Flow 6
4. Flowchart Card Payment 7
5. API Service 8

A. Login 8

I. Request 8  
II. Response 10

B. General Device Key 11

I. Request 12  
II. Response 13

C. Apps Config Rules 15

I. Response 16

D. CDCP Key 18

I. Request 18  
II. Response 19

E. CDCP Sale Transaction 22

I. Response 24

F. History Card Payment Transaction 27

I. Response 28

G. Settlement Process 30

I. Request 30  
I. Response 31

H. Void Transaction 34

I. Request 34  
II. Response 35

I. Void Customer Sign 38

I. Request 38  
II. Response 39

J. History Void Transaction 40

I. Request 41  
II. Response 41

K. Void Print Receipt 44

I. Request 44  
II. Response 45

L. Reversal Transaction 46

I. Request 46  
II. Response 47

6. Response Code List 48  
   7.References 51

# Document Information

Document Name : Card Api Service Documentation Specification v1.2

Document Status : Final

Document Release : 30 Juni 2025

List of Change

<table><tr><td>Version</td><td>Date</td><td>Description</td><td>Modified By</td></tr><tr><td>1.0</td><td>May 16, 2025</td><td>Initial Document</td><td>Muhammad Ryan Hadi Pratama</td></tr><tr><td>1.1</td><td>June 11, 2025</td><td>Revision Document</td><td>Muhammad Ryan Hadi Pratama</td></tr><tr><td>1.2</td><td>June 30, 2025</td><td>Revision Document : 
• Changes Request Body for API CDCP Sale Transaction.
• Add API Void Transaction.
• Add API Void Customer Sign.
• Add API Void Print Receipt.
• Add API History Void Transaction.
• Add API Reversal Transaction.
• Changes Response Code List.</td><td>Muhammad Ryan Hadi Pratama</td></tr><tr><td>1.3</td><td>October 20, 2025</td><td>Revision Document : 
• Add List Response Code Middleware</td><td>Muhammad Ryan Hadi Pratama</td></tr></table>

# 1. Introduction

The Credit Debit Card Payment API Service by Cashlez provides a seamless and secure way for merchants and partners to integrate card-based payments into their application or systems. Built on the Card Payment framework established by Bank Indonesia, this API enables standardized and interoperable card payment transactions across various payment service providers.

Cashlez, a licensed and trusted payment gateway in Indonesia, delivers this API service to simplify digital transactions, enhance customer experience, and support businesses in accepting cashless payments efficiently.

The Credit Debit Card Payment API allows partners to:

- Initiate real-time payment requests using debit and credit cards.
- Check payment status.
- API transaction history.

# 2. Purpose

The purpose of the Credit Debit Card Payment API Service by Cashlez is to provide a standardized and efficient interface for integrating card-based payment functionalities into third-party systems, applications, or platforms. This API empowers developers and merchants to :

- Enable real-time processing of debit and credit card payments through an integrated and secure payment system.
- Facilitate smooth and cashless transactions using a standardized card payment method accepted by all Indonesian payment providers.
- Automate payment status checks and confirmations to ensure accurate and reliable transaction tracking.

Streamline settlement and reconciliation processes by programmatically accessing detailed transaction data..

By using this API, partners can accelerate integration, reduce operational complexity and offer a consistent digital card payment experience across their ecosystem, while remaining compliant with payment regulations set by Bank Indonesia.

# 3. Integration Flow

![](images/9e9ee4b4d18027cce3b25194af06a8902a95d7cd29ab2a03e37a4266acde6789.jpg)  
Picture 1. Integration Flow

# 4. Flowchart Card Payment

![](images/42c9f4440a3b664de032d70913f283c851199c95b776bca00b2812e481f96972.jpg)  
Picture 2. Flowchart Dip Transaction

![](images/d4a5aac6846bd140ddc68981acc7fdea92894567f5dbd0b82a1b92928f3a212e.jpg)  
Picture 3. Flowchart Tap Transaction

# 5. API Service

This environment is used for Production,Pre Production and Development

<table><tr><td>Host (Production live)</td><td>https://lionfish-decoupling.cashlez.com</td></tr><tr><td>Host(Pre Production)</td><td>https://octopus-decoupling.cashlez.com</td></tr><tr><td>Host (Development)</td><td>https://tucanos-miniatm.cashlez.com</td></tr></table>

# A. Login

Login used to identify the user and got the token for use in another request.

<table><tr><td>Path</td><td colspan="2">/MmCorePsgsHost/v1/login</td></tr><tr><td>Method</td><td colspan="2">POST</td></tr><tr><td rowspan="2">Header</td><td>Key</td><td>Value</td></tr><tr><td>hit-from</td><td>{Prefix}-{device_timestamp}-{random 8 alphanumeric}e.g.: rest-1741838502-WE323SDW Prefix List: rest=Backend system app=Mobile Application box=Soundbox</td></tr></table>

# I. Request

Param of body request for Login.

<table><tr><td>Param</td><td>Field Requirement</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>device_timestamp</td><td>M</td><td>String</td><td>13 (Epoch)</td><td>Timestamp with epoch format</td></tr><tr><td>visibleUsername</td><td>M</td><td>Boolean</td><td>1 (True or False)</td><td>Visible username “True” or “False”</td></tr><tr><td>pass_hash</td><td>M</td><td>String</td><td>64</td><td>Hash password</td></tr><tr><td></td><td></td><td></td><td>(Fixed)</td><td></td></tr><tr><td>username</td><td>M</td><td>String</td><td>4-32</td><td>User access. Provided by Cashlez</td></tr></table>

```txt
JSON   
Example of body request: { "device_timestamp": "1751867901152", "是不可能Username": false, "pass_hash": "28d92cb91eb5db7e4884374b65ab7f13e45d93a375c66ee99086dd03c444412f", "username": "ittest02" }
```

Password hash value is combined with this formula:

1. Plaintiff -> MD5 Encrypted Source
2. Timestamp -> Epoch Source
3. Timestamp [Epoch] + MD5 Encrypted → SHA-256 Encrypted Source

Example of Password hash:

- Plaintiff = 123456
- MD5 Encrypted = e10adc3949ba59abbe56e057f20f883e
- Timestamp = Monday, 7 July 2025 12:58:21.152 GMT → 1751867901152
- Password Hash (SHA-256) = 1751867901152e10adc3949ba59abbe56e057f20f883e

28d92cb91eb5db7e4884374b65ab7f13e45d93a375c66ee99086dd03c444412f*

\*this is your password hash value

# II. Response

Below is the param of body response for Login.

<table><tr><td>Param</td><td>Data Type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>response_code</td><td>String</td><td>4</td><td>Response Code</td></tr><tr><td>merchant_address2</td><td>String</td><td>50-100</td><td>Address 2</td></tr><tr><td>merchant_address1</td><td>String</td><td>50-100</td><td>Address 1</td></tr><tr><td>midware_timestamp</td><td>String</td><td>10 (Epoch)</td><td>Time process</td></tr><tr><td>merchant_name</td><td>String</td><td>50-100</td><td>Merchant name</td></tr><tr><td>merchant_id</td><td>Integer</td><td>≤5</td><td>Merchant Unique ID</td></tr><tr><td>message</td><td>String</td><td>≤10</td><td>Message</td></tr><tr><td>version</td><td>object</td><td>-</td><td>Information about version</td></tr><tr><td>crypto_ver</td><td>String</td><td>≤10</td><td>Version of the encryption library used</td></tr><tr><td>psgs_ver</td><td>String</td><td>≤10</td><td>PSGS Version (Payment Switching Gateway Service)</td></tr><tr><td>token</td><td>String</td><td>&gt;=150</td><td>JWT authentication token</td></tr><tr><td>container_env_name</td><td>String</td><td>≤50</td><td>Docker Environment Name</td></tr><tr><td>print Receipt merchant_name</td><td>String</td><td>≤50</td><td>Merchant name to be printed on the receipt</td></tr><tr><td>print Receipt_address_line_2</td><td>String</td><td>≤100</td><td>Second address line on the receipt</td></tr><tr><td>print Receipt_address_line_1</td><td>String</td><td>≤100</td><td>First address line on the receipt</td></tr><tr><td>status</td><td>String</td><td>≤10</td><td>Message status</td></tr></table>

JSON

Example Response of Login :

```json
{
    "response_code": "0000",
    "merchant_address2": "J1 Jend Sudirman No Kav 33",
    "merchant_address1": "Gd Atria @Sudirman Lt.23",
    "midiware_timestamp": "1751867902",
    "merchant_name": "Cashlez IT 2",
    "merchant_id": 364,
    "message": "LOGIN SUCCESS.,
    "version": {
        "crypto_ver": "v1.5.0",
        "psgs_ver": "v1.0.1"
    },
    "token":
    "eyJhbGci0iJIUzUxMiJ9.eyJzdWIiOiJpdHRlc3QwMiIsImlzcyI6Imh0dHA6Ly9jb3JlLXBzZ3M
    tcGxhaW4yL01tQ29yZVBzZ3NlB3N0L3YxL2xvZ2luIiwiaWF0IjoxNzUxODY30TAYLCJleHAI0jE3
    NTk4MTY3MDJ9.TcKE0Tgpr1gIy9x0eL-x2RWmZ2-i2smj-_uaIX6vJGU-I7CiMFA4vrzU0tzM_9d
    VUeoJ0oH2ezMhGwx3sX94w",
    "container_env_name": "cash-prod OCTopus.be1.docker",
    "print Receipt merchant_name": "Cashlez IT 2",
    "print Receipt address line_2": "Jakarta Pusat,Tanah Abang",
    "print Receipt address line_1": "Gd Atria @Sudirman Lt.23",
    "status": "OK"
}
```

# B. General Device Key

The next step involves generating a pair of RSA public and private keys with key length 2048. These keys are required for each machine or device that will access the Cashlez General Key . Source

"The public key is included in the body of the request when calling the General Device Key service.

The private key must be securely stored and will be used to decrypt the encrypted data returned in the response from the General Device Key service."

The generated RSA key pair should be saved securely, as it will be used for subsequent processes, according to the specific key pair values.

<table><tr><td>Path</td><td colspan="2">/MmCorePsgsHost/v1/get_general_device_key</td></tr><tr><td>Method</td><td colspan="2">POST</td></tr><tr><td rowspan="3">Header</td><td>Key</td><td>Value</td></tr><tr><td>Authorization</td><td>JWT Token from Login response</td></tr><tr><td>hit-from</td><td>Value is same of Login request</td></tr></table>

# I. Request

Param of body request for General Device Key:

<table><tr><td>Param</td><td>Field Requirement</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>device_id</td><td>M</td><td>String</td><td>≤20</td><td>Device Identifier (From Device EDC)</td></tr><tr><td>device_timestamp</td><td>M</td><td>String</td><td>13 (Epoch)</td><td>Timestamp with epoch format</td></tr><tr><td>pub_key</td><td>M</td><td>String</td><td>≤216</td><td>Public key</td></tr></table>

JSON

```javascript
Example of Request Body : { "device_id": "PB10211W21557", "device_timestamp": 1751867902613, "pub_key": "MIIBIjANBgkqhkiG9w0BAQEFAAAOCAQ8AMIIBCgKCAQEAg+ahhosv5iTh5hTpCF5otmD9+o5gnjjuyW2ZYqCp121sogQpvpg7GZMTj0cYk4NEpck8QmHfzU8yYWfFVpDHDTCWTI/4ZnmPZ9Dd/WH9hPLt L1lewb2x/EnSXm9cz3SiaCme2QmKJBMMuyztLF+Igj9bqJ4E4377WXGrIdA7hqqBM505avVu8+p0ri YGg0CWHKwxhJ8HgAXmq/iD1LrF/eF1ulZipfWrfTRg/HNLFTBpHATPfpd6PXXehJf1XxxFCS36Xpu q0X6UKtn0erhSwJ1sQ1wxp0mAsMK8d9RcZKKXpdjVk/zhn6ns4NbFK0nNLF1PVjSagHN90zMcCWic QQIDAQAB" }
```

# II. Response

Below is the param of body response for General Device Key.

<table><tr><td>Param</td><td>Data Type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>response_code</td><td>String</td><td>4</td><td>System response code for the key download process</td></tr><tr><td>midware_timestamp</td><td>String</td><td>10 (Epoch)</td><td>Timestamp of the process in epoch format</td></tr><tr><td>enc_keys</td><td>Object</td><td>-</td><td>Encryption Keys</td></tr><tr><td>pin_block_mk_universal</td><td>String</td><td>≤512</td><td>-</td></tr><tr><td>general_ksn</td><td>String</td><td>≤512</td><td>Key Serial Number used for general data encryption</td></tr><tr><td>general_ipek</td><td>String</td><td>≤512</td><td>Initial Encryption Key used for data</td></tr><tr><td>amount_ksn</td><td>String</td><td>≤512</td><td>Key Serial Number used for transaction amount encryption</td></tr><tr><td>amount_ipek</td><td>String</td><td>≤512</td><td>Initial Encryption Key used for transaction amount</td></tr><tr><td>pin_block_wk_universal</td><td>String</td><td>≤512</td><td>-</td></tr><tr><td>message</td><td>String</td><td>≤10</td><td>Result message of the key download process</td></tr><tr><td>version</td><td>Object</td><td>-</td><td>Information about Version</td></tr><tr><td>crypto_ver</td><td>String</td><td>≤10</td><td>Version of the cryptographic library used</td></tr><tr><td>psgs_ver</td><td>String</td><td>≤10</td><td>Version of the Payment Switching Gateway Service</td></tr><tr><td>status</td><td>String</td><td>≤10</td><td>Final status of the key download process</td></tr></table>

# JSON

```txt
Example Response of General Device Key : { "response_code": "0011", "container_env_name": "cash-prod.octopus.be1.docker", "midiware_timestamp": "1751867902", "enc_keys": { "pin_block_mk_universal": "5B7677D75676C33D2FBB0A9BF0AB0B8C6F2E7603EC42C4F99F4EE7C9D17F8C35A03200E19E97 68D7C49D0BD6FBD61E801EE76EC47A115BB197A59DBA4938FA0E5667D4954D8FB5C90A347DD5F C0E2CC050A5AB0D0E886247C7C53719F1438577B77DD37E56F05A3DCF60FF8D1B48E4414253BA B72C0A617CD9393C5B359FEB6A079012862E93250BDB20EA0C87DAAD7215DD5FE38DC8D8551AB A096049A6A4DEB805334C0FC8F4A1E123AB3375F3E9279601D36F40E6C9D0D962E0FDBF88C9FB DE3F8E6818A2225D65606F298501A28C25D5D31D9BDC5EE4FD0FCFAD7E3F7E7E6E2BE87B5695C 8E284CE1560BA2A9E0FDAB9A39B47C2D6F4B485D3AE2E63C8ED", "general_ksn": "3F663658FC83074E52617FD21DC2FD615BB0C9CBF04AA7C5E84FA29A00714F36CAF49078A0BA D4D0E55FB19B2CB3B3E58AFA28E028D6F1AD3CCA5F0C638F30BBCE073AC04522B63A16E32C68A 5A9CF1823A5C92140C454FC6CBF889854FA7656600EA6C3453CA31F7015E8CC11E8DED3A8B711 A43CE3BC1701A23C471C2A1916A1F036205D9E76C8524C2F1DB5C81E47744311649FA91FF36C7 A6F06E376279B38DC1BF91D90608D38CC8463528F08C1AD5EFEB9D5243527509527061BA9EE6E 76361D8A21FAF8FBEE8886D5500C0E8D55F51839F35C3BEAC131B524252E8CC5EECCO23A4BD849 7739F58GFA91C0E5A0B83022059697F4012975A9D4E5E8C4EC626", "general_ipek": "1E68EOC7495EOAE163E77529F3CFD01BAC4F916FE9516A16B5D51875DEF315BD259296824AE FEF570079074851CB6B4399F8F06174TDF9D522222E7OB607BE0396866326D6A0D03D0EF978F4 FE63278C2C63901E2383ED33291EC1F5408BAD21FC3F4145CEC3O6C96538487983C877E26FCEA 8F29E291527096D03623F9362BDE5B4D12D653EF056F28C1EF5068DB7DA7519E61C2E666A7594 FFAOBA9F4CB822F3I2D9907ACCF677CDB92522D73274B821B1EF96151E03A7032OFA396EOF7 0BEDB63C091A38227D07D2I4C6A61C1BFABBCQ553F0CA28EEOBA467B742B3495725CEO5CC2D17D 7OELCD242BD9D1DCA443436F76E8CA27F983DDC5666F4AD99DCQ", "amount_ksn": "67OELB4AC8CCACCBBOABC932A5F1OEOA44695238OIEO6ZF4D6483F5983B4E5F7F628CTDAOBD 9 F347465OBE73947A92C5FDI2O8G86E9DA63DD467S973OAIOTF8SBJBGBCSCCLD4ZJNOSK 8O8GCE24C7BFB28CD53EC6OHTD6GCTZMIDZLAFSILTRETTAGTITRANSDTCAZPAFFGGIBAEFA 5C7GSEFGSCEGCEBDEHJIOAOEEIAOFAASLMAISDCACACNEWBSLQTDZSAHFFSGSKELAEEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAEAE
```

```json
"pin_block_wk_universal": "1836505FB3FA35441B1F2A84DB90990621C6E1361E0A9C128F28E223C3EC69FCA6CA1E9922A2 344C18293C7A809E7F63AD6DAA3F0278B625C540C52EB71BF6540A77827FD78E27B5A61469F96 84B8DF09CD7DA3284CF7A668467DA2F5209D23F517FA695610F186E997614675FC4B7BD9F198A B919217D9BABF2A64B4E378554B2947759ACA6CF7BB76E60B08743ABEE71D929572F76A6DECB0 0DA73E0746A64140FF69746A3C9C81B05BF373A23966DD18AE1812F31BF31FCEC69D0CD31C986 0FB9489547E4D126FB667AE088A3CDF5AC3558FF241D4DFFD2A8ECE2DD37132D469FA755F3AE6 EE8B135B0C41CDBC7551E85E6EDC14B1CD7492FE594BFDC0455" }, "message": "NOT DEFINE RESPONSE CODE.", "version": { "crypto_ver": "v1.5.0", "psgs_ver": "v1.0.1" }, "status": "OK" }
```

This API is used to retrieve the following cryptographic parameters:

- general_ksn
- general_ipek  
  amount_ksn  
  amount_ipek

The four data values above are still in encrypted form and must be decrypted using a private key. From the decrypted result, only the last 20 digits of general_ksn and amount_ksn are used. For general_ipek and amount_ipek, only the last 32 digits are used.

# C. Apps Config Rules

Apps Config Rules are used to retrieve the Application General Configuration.

<table><tr><td>Path</td><td colspan="2">/MmCorePsgsHost/v1/get.application_general_config</td></tr><tr><td>Method</td><td colspan="2">POST</td></tr><tr><td rowspan="2">Header</td><td>Key</td><td>Value</td></tr><tr><td>Authorization</td><td>JWT Token from Login response</td></tr><tr><td></td><td>hit-from</td><td>Value is same of Login request</td></tr></table>

# I. Request

Param of body request for Apps Config Rules.

<table><tr><td>Param</td><td>Field Requirement</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>device_timestamp</td><td>M</td><td>String</td><td>13 (Epoch)</td><td>Timestamp with epoch format</td></tr></table>

```txt
JSON Example of body request: { "device_timestamp": "1690214154546" }
```

# I. Response

Below is the param of body response for Apps Config Rules.

<table><tr><td>Param</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>response_code</td><td>String</td><td>4</td><td>System response code for the Apps Config Rules</td></tr><tr><td>pos_request_type</td><td>String</td><td>≤2</td><td>Type of POS Request</td></tr><tr><td>midware_timestamp</td><td>String</td><td>10 (Epoch)</td><td>Timestamp of the process in epoch format</td></tr><tr><td>message</td><td>String</td><td>≤100</td><td>Result message of the Apps Config Rules</td></tr><tr><td>version</td><td>Object</td><td>-</td><td>Information about Version</td></tr><tr><td>crypto_ver</td><td>String</td><td>≤10</td><td>Version of the cryptographic library used</td></tr><tr><td>psgs_ver</td><td>String</td><td>≤100</td><td>Version of the Payment Switching Gateway Service</td></tr><tr><td>is-payment.application_unattended</td><td>Boolean</td><td>1 (True / False)</td><td>Indicates whether the payment application operates unattended</td></tr><tr><td>status</td><td>String</td><td>≤10</td><td>Final status of the key download process</td></tr><tr><td>app_gen_config</td><td>Array of Object</td><td>-</td><td>Information about App General Config</td></tr><tr><td>is_enable</td><td>Boolean</td><td>1 (True / False)</td><td>Information payment method enable or disable</td></tr><tr><td>payment_method</td><td>String</td><td>≤10</td><td>Type of Payment Method</td></tr></table>

```json
JSON   
Example Response of App Config Rules : { "response_code": "0020", "container_env_name": "cash-prod. octopus.be1.docker", "pos_request_type": "1", "midware_timestamp": "1751873748", "message": "GET APPLICATION GENERAL CONFIG SUCCESS.", "version": { "crypto_ver": "v1.5.0", "psgs_ver": "v1.0.1" }, "is-payment.application_unattended": false, "status": "OK", "app_gen_config": [ { "is_enable": true, "payment_method": "cdcpl" }, { "is_enable": true, "payment_method": "qrps" }
```

```txt
1
```

# D. CDCP Key

The next step involves generating a pair of RSA public and private keys with key length 2048. These keys are required for each machine or device that will access the Cashlez CDCP Device Key. Source

"The public key is included in the body of the request when calling the CDCP Device Key service.

The private key must be securely stored and will be used to decrypt the encrypted data returned in the response from the CDCP Device Key service."

The generated RSA key pair should be saved securely, as it will be used for subsequent processes, according to the specific key pair values.

<table><tr><td>Path</td><td colspan="2">/MmCoreCdcpHost/v1/get_cdcp_device_key</td></tr><tr><td>Method</td><td colspan="2">POST</td></tr><tr><td rowspan="3">Header</td><td>Key</td><td>Value</td></tr><tr><td>Authorization</td><td>JWT Token from Login response</td></tr><tr><td>hit-from</td><td>Value is same of Login request</td></tr></table>

# I. Request

Param of body request for CDCP Key.

<table><tr><td>Param</td><td>Field Requirement</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>device_id</td><td>M</td><td>String</td><td>≤20</td><td>Device Identifier (From Device</td></tr><tr><td></td><td></td><td></td><td></td><td>EDC)</td></tr><tr><td>device_timestamp</td><td>M</td><td>String</td><td>13 (Epoch)</td><td>Timestamp with epoch format</td></tr><tr><td>pub_key</td><td>M</td><td>String</td><td>≤216</td><td>Public Key</td></tr></table>

# JSON

```txt
Example of Request Body : { "device_id": "PB10211W21557", "device_timestamp": 1751867902328, "pub_key": "MIIBIjANBgkqhkiG9w0BAQEAAOCAQ8AMIIBCgKCAQEAg+ahhosv5iTh5hTpCF5otmD9+o5gnjju yW2ZYqCp121sogQpvpg7GZMTj0cYk4NEpck8QmHfzU8yYWfFVpDHDTCWTI/4ZnmPZ9Dd/WH9hPLt Llewb2x/EnSXm9cz3SiaCme2QmKJBMmuyztLF+Igj9bqJ4E4377WXGrIdA7hqqBM505avVu8+p0ri YGg0CWHKwxhJ8HgAXmq/iD1LrF/eF1ulZipfWrfTRg/HNLFTBpHATPfpd6PXXehJf1XxxFCS36Xpu qOX6UKtn0erhSwJ1sQ1wxp0mAsMK8d9RcZKKXpdjVk/zhn6ns4NbFK0nNLF1PVjSagHN90zMcCWic QQIDAQAB" }
```

# II. Response

Below is the param of body response for CDCP Key.

<table><tr><td>Param</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>response_code</td><td>String</td><td>4</td><td>System response code for the Apps Config Rules</td></tr><tr><td>midware_timestamp</td><td>String</td><td>10 (Epoch)</td><td>Type of POS Request</td></tr><tr><td>enc_keys</td><td>Object</td><td>-</td><td>Information about Encryption Keys</td></tr><tr><td>emv_ksn</td><td>String</td><td>≤512</td><td>Key Serial Number used for encryption EMV Data (TLV)</td></tr><tr><td>pin_ipek</td><td>String</td><td>≤512</td><td>Initial Encryption Key used for PinBlock</td></tr><tr><td>track_ksn</td><td>String</td><td>≤512</td><td>Key Serial Number used for encryption
Track2 Data</td></tr><tr><td>emv_ipek</td><td>String</td><td>≤512</td><td>Initial Encryption Key used for EMV
Data (TLV)</td></tr><tr><td>pin_ksn</td><td>String</td><td>≤512</td><td>Key Serial Number used for encryption
PinBlock</td></tr><tr><td>track_ipek</td><td>String</td><td>≤512</td><td>Initial Encryption Key used for Track2
Data</td></tr><tr><td>message</td><td>String</td><td>≤100</td><td>Result message of the key download process</td></tr><tr><td>version</td><td>Object</td><td>-</td><td>Information about Version</td></tr><tr><td>crypto_ver</td><td>String</td><td>≤10</td><td>Version of the cryptographic library used</td></tr><tr><td>psgs_ver</td><td>String</td><td>≤10</td><td>Version of the Payment Switching Gateway Service</td></tr><tr><td>status</td><td>String</td><td>≤10</td><td>Final status of the key download process</td></tr></table>

JSON

Example Response CDCP Key :

"response_code": "0011",

"container_env_name": "cash-prod.octopus.be1.docker",

"midiware_timestamp": "1751867902",

"enc_keys": {

"emv_ksn":

"25B33DCEB1F5F450E16BAB89A75D9BEDF184E9E9064E6696E89A49F9C6623E85823D956B0698

D534872B9C5A5FCBBAEDB95E4528CA8CE51008CB511CF45C85113A735547F68B1512B1023C108

F875A0E77FF0384F488AB1543D4B01FDA3FD2725255D704A648D1E7D398E6240071B367D0D740

4143D303F242CAD71E438575B976B8D4322B8431AF071CB47F914B2BA67D49BCBDB4D038B0948

CE387F061433DEC868821DBC9E66F16DCA6149C85910937380F8071DEB10EEC7CE1E76D1EBDF0

0E4DABD75C8EF499F31AD6507177A9B5556D3649A527F8A4157C22BAA56EBAB904CE5ABE751F5

A58D31934FB89062229BDCB8D7B2A29AC63391E0612CDDEDFBD",

"pin_ipek":

"54C0D8C755BEDE4F2BCE2D2F31EA1704213DEC12F947D18BDA3B18D8DE466F2BE48215A3DF27

AD47138B9C4B779A46A002DEB70953662B983182480318A58BFBC9E81201DC4C5515CB9C16FD2

3D514538AEBC25B3B6C78632FAC296CD852E30677AF00360892121F33949BD435213E69A571BC9AECF51CAAF977DC71CA682E3B18B53565A22AE9D0C3C87CF88F549709B40E92BA75E6EAFC6BE4C7CA0951E59C33258F8F5C94A0F8D1F9DB1CA8BE386B68633BBAD4431B39F7CF5CED7054CE8A47610B1A6437FA32454DD8E9B71A1F7984289C84F4D957373B2F7EB8163CB692E40F325970431AA7108B380D539FA4E48E5DC33A0CA58B6F8C3C745345335E06",

"530060EB665D43DECF9FAF38AF9FEBCE96186C64E720286165E3506CF47406E6C8FCC1D047F6 68F15739F63A14E522F6C97DBA27895E853B05CB8C3167BF51E90FA7786DAF764BC0F2DC58CA7 215385C0A88A66DA44152AA67C59D645A878B8A4B6B367599159217DBFCF91637EC6B6820AE85 23C7CA54B2BD172D0BEAE854A3A67D0B6C03347741D7F93D7CBD0519D86C4AF1380DA581CFB1B FB323BA6738E3AA95AAD0B51D66AA7E0E0BEF4125F64D0992A25A4C23C61F52E447E16B58138 AED3217826C0349FC28D8177B45634D4CBA2AAE52185E8D7E70CDC8F8365386E5826881230184 64EF1DBE55C337BA01193FA9613F4DFAE36B36477A356BA34DD",

"3BBA2F6AA431FCDBA0FAB053468D4DA4BE2823ADDC6553B1C8CD8F7EBCC6C4B15F0D466640842ACC1A128F98B0333E3564971318B6C7267F50E586A58F76A7B21D336556F132E3D24ADF6B98759E7D55D223ACD0481EC2FA0A17E27BCD571A4F887C4707E93805ECC012319427EC511BC529853B31186A8103E933641978112F61C6F4E19E4A7F571526A7A8AF5BE72A075D8CE4873F022A7CA96B032FBFC66F4DC30D721D54BD1C3EDBA2021FD67635BAA25706610DDF8F52B86BF075739ACF48B678B688BDFD7124604E587419FEA61FF8B3C9004C5FAB5815EA036733DDA05027B9F776746AE28F9BCB211A9393FEA2F59A5E9C76CAF56A507482A7EB62",

"40C2E910C94370E692B68E418FF3E81B8F9BEA0CB8956C60927DC98850F1EA585BB643354EEA7B5414C7F5DDAC67F09092A98F74A07EA4A349ACB1B206357C6CBE31410B62DBA9E6876A5B46DA77825CDD6B378A898A63AB621E54156E9D0983A0CF1FBDABDB83703A611E5EA47E1EB1D3FA9241405B7F5789533254F605CDAC32E49C36CA4A100F0EEC9379C542DB92B8653CB9A7F869EB345379CF6F2C77762333E839C05001BF3FEDEC1569E9A2780DDBAD8FAFEFC17197447F526602462FBCF10771FB5906826278D442D987F5883DDC2998CD7305015E3F96D19A531A3DB0DD38D71FE4C70417A65A913EFE71A29BBC4AF94CE11E04E549F6CA4E75B1B",

"12E0E3AD568E792F32D795D95CF7DD364BF4987E36BDB51BB4C403DF5A82DB7E0AB8BEC9F273 A070A0743F2B10D0E3EB85635E4F0F1B3DAE2E4C35E46929C218785ADD51A52B3AF6A075604A1 641E4D6618B939970B6E5CF30683DDCC9983CF8C82C8DA984ADD4B1AA990D4F3FF5283EF8EEC4 A63616E7657F4E7F8AF4A1933BD1112D0CC1448D664DD0DC4746921BB2BD4BA91CE852081B13F F5860C4A34B8D971261E7AF342E36C3922BE83E430267C45B1780DD506B4B0FEC005ECB09F17B 08A76F0F90D99A1AB42065F09175086F7117753D32BC6633BDDC9AB4533A706F84CBD441F4134 04BD31C51FB149053074D27E843B1D5427317266B726530F81A"

"track_ksn":  
"emv_ipek":  
"pin_ksn":  
"track_ipek":
```json
}, "message": "KEY DOWNLOAD SUCCESS.", "version": { "crypto_ver": "v1.5.0", "psgs_ver": "v1.0.1" }, "status": "OK" }
```

# E. CDCP Sale Transaction

This API is used for processing payments via card using the Dip or Swipe method.

<table><tr><td>Path</td><td colspan="2">/MmCoreCdcpHost/v1/sale/sale_trx</td></tr><tr><td>Method</td><td colspan="2">POST</td></tr><tr><td rowspan="3">Header</td><td>Key</td><td>Value</td></tr><tr><td>Authorization</td><td>JWT Token from Login response</td></tr><tr><td>hit-from</td><td>Value is same of Login request</td></tr></table>

# I. Request

Param of body request for CDCP Dip or Swipe Transaction.

<table><tr><td>Param</td><td>Field Requirement</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>amount_ksn_index</td><td>M</td><td>String</td><td>≤10</td><td>Amount KSN index for amount</td></tr><tr><td>base_amount_enc</td><td>M</td><td>String</td><td>16</td><td>Total amount encryption</td></tr><tr><td>base_amount_hash</td><td>M</td><td>String</td><td>128</td><td>Total amount hash</td></tr><tr><td>device_id</td><td>M</td><td>String</td><td>≤20</td><td>Device Identifier (From Device EDC)</td></tr><tr><td>device_timestamp</td><td>M</td><td>String</td><td>13 (Epoch)</td><td>Timestamp with epoch format</td></tr><tr><td>emv_ksn_index</td><td>M</td><td>String</td><td>≤5</td><td>Emv KSN index for EMV Data</td></tr><tr><td>emv_req_len</td><td>M</td><td>Integer</td><td>≤3</td><td>Length of the encrypted EMV transaction data</td></tr><tr><td>emv_req_enc</td><td>M</td><td>String</td><td>≤400</td><td>Encrypted EmvData for a EMV card Data transaction</td></tr><tr><td>entry_mode</td><td>M</td><td>String</td><td>3</td><td>Information about type card transaction DIP:051</td></tr><tr><td></td><td></td><td></td><td></td><td>TAP:072</td></tr><tr><td>pin_ksn_index</td><td>M</td><td>String</td><td>≤5</td><td>PIN KSN index for PinBlock transaction</td></tr><tr><td>pinblock_enc</td><td>M</td><td>String</td><td>≤16</td><td>Encrypted PinBlock for a PIN transaction (DUKPT)</td></tr><tr><td>pos_cloud_pointer</td><td>M</td><td>String</td><td>≤15</td><td>Value : format
DRC-initialMerchant-randomHex
String 15 -&gt; example:
DRC-CSZ-68EAECD1C6DFA2B7</td></tr><tr><td>pos_request_type</td><td>M</td><td>String</td><td>≤2</td><td>Value : 1</td></tr><tr><td>track_2_enc</td><td>M</td><td>String</td><td>≤32</td><td>Encrypted Track 2 data from the card (DUKPT)</td></tr><tr><td>track_2_hash</td><td>M</td><td>String</td><td>128</td><td>Hash of the Track 2 data for integrity verification (SHA-512)</td></tr><tr><td>track_2_len</td><td>M</td><td>Integer</td><td>≤3</td><td>Length of the encrypted Track 2 data (DUKPT)</td></tr><tr><td>track_ksn_index</td><td>M</td><td>String</td><td>≤5</td><td>KSN index for the Track 2 transaction</td></tr><tr><td>trx_mode</td><td>M</td><td>Integer</td><td>≤2</td><td>Value : 1</td></tr></table>

```txt
JSON   
Example of Request Body : { "base_amount_hash": "42e93ab61e9641044b7f579df5a301c5cdfb23fbe59d2e21749c72927d1e6536fe30a0e63c1d e59828d2c718f6625335782d89f46fe95ba451875b6eadb5d867", "track_2_hash": "d569fa912f21e9e356073de8525a66a57efb2d79a95fe54a9f15b4fdb2d997cf417e8ca47cc 2d14038c8868160fa7c6fc399379ec3cc4eeb040368fdc5a3b53", "track_ksn_index": "C1322", "device_id": "PB10211W21557", "track_2_enc": "A0848B02F3F50F08FBA8F01A44212D3C4C6C3DC14DE236B1",
```

```javascript
"entry_mode": "051", "track_2_len": 38, "amount_ksn_index": "2B590", "trx_mode": 1, "pinblock_enc": "CF492281D06C83AC", "base_amount_enc": "53F5EA955DE2FCED", "env_ksn_index": "61431", "pin_ksn_index": "E6B8F", "device_timestamp": "1751874818181", "pos_request_type": "1", "env_req_enc": "28FCF900141801023437BB984B297FF38D91C0BDBBCCF16EF9599E63027C4DC98CE87B2A8ACE A11FFC7FE96267F0382FF2E34E874364E1EEB3B08D0502B8EED4E1E76506403A11C9D3E79AF54 2E352B07C133846CFBFAC972A2A9CEDF7308D371DDA119F673A8C010C3963C37DD36C926978F8 4446317E5DBA178027468CD246ABC2B16458AAC03A08D98F138695D796209760553A691D2635B 665952B129D7A70862A1B7B0BACC36CA5F6927FB399B5CB4D02EDC635040EEB15AA8C6FF38C9C ", "pos-cloud_pointer": "DRC-CSZ-68EAECD1C6DFA2B7", "env_req_len": 378, "is_refund": false }
```

# I. Response

Below is the param of body response for CDCP Sale Transaction.

<table><tr><td>Param</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>response_code</td><td>String</td><td>4</td><td>System response code for the CDCP Sale Transaction</td></tr><tr><td>is_debit_flag</td><td>Boolean</td><td>1 (True / False)</td><td>Flagging for debit or not</td></tr><tr><td>card expiry_date</td><td>String</td><td>4</td><td>Card expiration date in MMYY format</td></tr><tr><td>card_holder_name</td><td>String</td><td>26</td><td>Cardholder name as printed on the card</td></tr><tr><td>batch_group</td><td>String</td><td>≤20</td><td>Related transaction batch group</td></tr><tr><td>mid</td><td>String</td><td>≤15</td><td>Merchant ID linked to the transaction</td></tr><tr><td>tid</td><td>String</td><td>≤8</td><td>Terminal ID used for the transaction</td></tr><tr><td>host_date</td><td>String</td><td>4</td><td>Date used by the host to record the transaction (MMDD format)</td></tr><tr><td>pos_request_type</td><td>String</td><td>≤2</td><td>Type of POS request</td></tr><tr><td>invoice_num</td><td>String</td><td>10</td><td>Information about Invoice Number</td></tr><tr><td>base_amount</td><td>Integer</td><td>≤15</td><td>Base amount of the processed transaction</td></tr><tr><td>approval_code</td><td>String</td><td>≤6</td><td>Approval code provided by the payment authorization system</td></tr><tr><td>midware_timestamp</td><td>String</td><td>10 (Epoch)</td><td>Middleware timestamp when the response is received, in UNIX timestamp format (seconds)</td></tr><tr><td>message</td><td>String</td><td>≤100</td><td>Result message of the CDCP Dip Transaction</td></tr><tr><td>batch_num</td><td>String</td><td>≤5</td><td>Transaction batch number used for the transaction group</td></tr><tr><td>version</td><td>Object</td><td>-</td><td>Information about Version</td></tr><tr><td>crypto_ver</td><td>String</td><td>≤10</td><td>Version of the cryptographic library used</td></tr><tr><td>cdcp_ver</td><td></td><td>≤10</td><td>Version of the library used</td></tr><tr><td>rrn</td><td>String</td><td>≤12</td><td>Transaction Reference Number</td></tr><tr><td>masked.pan</td><td>String</td><td>≤19</td><td>PAN (Primary Account Number) in masked format</td></tr><tr><td>print Receiptmercant_name</td><td>String</td><td>≤50</td><td>Information about Merchant Name</td></tr><tr><td>bin_result</td><td>String</td><td>≤20</td><td>Name of the card BIN group</td></tr><tr><td>host_time</td><td>String</td><td>6</td><td>Bank host transaction time</td></tr><tr><td>print Receipt_addrline_2</td><td>String</td><td>≤100</td><td>Second address line on the receipt</td></tr><tr><td>print Receipt_addrline_1</td><td>String</td><td>≤100</td><td>First address line on the receipt</td></tr><tr><td>status</td><td>String</td><td>≤10</td><td>Final status of the CDCP Dip Transaction</td></tr></table>

JSON

```jsonl
Example Response of CDCP Sale Transaction :   
{ "response_code": "0020", "is_debit_flag": true, "card expiry_date": "2908", "card_holder_name": "", "batch_group": "BNI_DEBIT", "mid": "000100914031166", "tid": "91416602", "host_date": "0707", "pos_request_type": "1", "invoice_num": "010905", "base_amount": 11, "approval_code": "145338", "midiware_timestamp": "1751874819", "message": "SALE APPROVED.", "batch_num": "000018", "version": { "crypto_ver": "v1.5.0", "cdcp_ver": "v1.0.3" }, "emv_ksn_index": "C7E15", "rrn": "000000011301", "emv_res_enc": "187DE62F07DC74E99F8F6D38717882AD", "container_env_name": "cash-prod OCTopus.be1.docker", "masked.pan": "537941******7809", "print Receipt merchant_name": "Cashlez IT 2", "bin_result": "BCA_DEBIT_BIN2", "host_time": "145338", "print Receipt_address_line_2": "Jakarta Pusat,Tanah Abang", "print Receipt address line_1": "Gd Atria @Sudirman Lt.23", "env_res_len": 24, "status": "OK" }
```

# F. Settlement Process

This API is used for the Settlement Process.

<table><tr><td>Path</td><td colspan="2">/MmCoreCdcpHost/v1/settlement</td></tr><tr><td>Method</td><td colspan="2">POST</td></tr><tr><td rowspan="3">Header</td><td>Key</td><td>Value</td></tr><tr><td>Authorization</td><td>JWT Token from Login response</td></tr><tr><td>hit-from</td><td>Value is same of Login request</td></tr></table>

# I. Request

Param of body request for Settlement Process.

<table><tr><td>Param</td><td>Field Requirement</td><td>Data type</td><td>Maximu m Length</td><td>Description</td></tr><tr><td>device_timestamp</td><td>M</td><td>String</td><td>13 (Epoch Millis)</td><td>The device time when the request is made, in Unix Timestamp format.</td></tr><tr><td>pos_cloud_pointer</td><td>O</td><td>String</td><td>≤50</td><td>Value invoice number partner or transaction id</td></tr><tr><td>pos_request_type</td><td>O</td><td>String</td><td>≤2</td><td>Value contains the integration model</td></tr></table>

```txt
JSON   
Example of Request Body : { "device_timestamp": "1690215871072", "pos_cloud_pointer": "", "pos_request_type": ""   
}
```

# I. Response

Below is the param of body response for Settlement Process.

<table><tr><td>Param</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>settlement_session_num</td><td>Integer</td><td>≤5</td><td>Transaction settlement session number, usually in numeric format.</td></tr><tr><td>response_code</td><td>String</td><td>4 (Fixed)</td><td>Response code for indicate execution status</td></tr><tr><td>container_env_name</td><td>String</td><td>≤50</td><td>Middleware environment name for this batch</td></tr><tr><td>midware_timestamp</td><td>String</td><td>10 (Epoch)</td><td>The middleware server time when the response is given, in Unix Timestamp format.</td></tr><tr><td>print Receipt 商
ment_name</td><td>String</td><td>≤50</td><td>The merchant name to be printed on the receipt.</td></tr><tr><td>message</td><td>String</td><td>≤100</td><td>Message related to the processing result (e.g.: "SETTLEMENT PROCESS DONE").</td></tr><tr><td>print Receipt addres
s_line_2</td><td>String</td><td>≤100</td><td>The second line of the merchant address to be printed on the receipt.</td></tr><tr><td>version</td><td>Object</td><td>-</td><td>Information system version</td></tr><tr><td>crypto_ver</td><td>String</td><td>≤10</td><td>The version of the security system used</td></tr><tr><td>cdcp_ver</td><td>String</td><td>≤10</td><td>The version of CDCP (Credit Debit Card Payment) used</td></tr><tr><td>print Receipt addres
s_line_1</td><td>String</td><td>≤100</td><td>The first line of the merchant address to be printed on the receipt.</td></tr><tr><td>status</td><td>String</td><td>≤10</td><td>The final status of the request (e.g., "OK" for success)</td></tr><tr><td>settlement_list</td><td>Array of Object</td><td>-</td><td>List of settlement results from various transaction batches</td></tr><tr><td>total_tip_amount</td><td>Integer</td><td>≤10</td><td>Total tip amount in this transaction batch</td></tr><tr><td>response_code</td><td>String</td><td>4 (Fixed)</td><td>Response code for indicate batch transaction status</td></tr><tr><td>second_settlement_flag</td><td>String</td><td>1 (true/false)</td><td>Indicator of whether this is an additional settlement for the same batch</td></tr><tr><td>batch_group</td><td>String</td><td>≤20</td><td>Transaction batch group</td></tr><tr><td>settlement_host_date</td><td>String</td><td>4 (Fixed)</td><td>Batch settlement date at the host, in MMDD format</td></tr><tr><td>mid</td><td>String</td><td>≤15</td><td>Merchants ID associated with this transaction batch</td></tr><tr><td>number_of_sale</td><td>Integer</td><td>≤5</td><td>Number of sales transactions in this batch</td></tr><tr><td>message</td><td>String</td><td>≤100</td><td>Message related to the batch settlement result (e.g.: "SETTLEMENT APPROVED.") .</td></tr><tr><td>batch_num</td><td>Integer</td><td>≤5</td><td>Transaction batch number being settled</td></tr><tr><td>number_oftips</td><td>Integer</td><td>≤5</td><td>Number of transactions with tips in this batch</td></tr><tr><td>tid</td><td>String</td><td>≤8</td><td>Terminal ID used for the transaction batch</td></tr><tr><td>nii</td><td>String</td><td>≤3</td><td>Network Identification Number</td></tr><tr><td>container_env_name</td><td>String</td><td>≤50</td><td>Middleware environment name for this batch</td></tr><tr><td>total_sale_base_amo unit</td><td>Integer</td><td>≤15</td><td>Total sales amount in this batch (in the smallest currency unit)</td></tr><tr><td>total_refund_base_amo unit</td><td>Integer</td><td>≤15</td><td>Total refund amount in this batch</td></tr><tr><td>number_of_refund</td><td>Integer</td><td>≤5</td><td>Total refund transaction in this batch</td></tr><tr><td>settlement_host_time</td><td>String</td><td>6 (Fixed)</td><td>Batch settlement time at the host, in HHMMSS format</td></tr></table>

```python
JSON   
Example Response of Settlement Process : { "settlement_session_num": 1, "response_code": "0061", "container_env_name": "docker", "midiware_timestamp": "1732888523", "print Receipt merchant_name": "Toko Iqbal",
```

```json
"message": "SETTLEMENT PROCESS DONE.", "print Receipt address line 2": "Paku Jaya, Kec. Serpong Utara", "version": { "crypto_ver": "v1.5.0", "cdcp_ver": "v1.0.3" }, "print Receipt address line 1": "Jl. Kayu Gede III Kel No.99", "status": "OK", "settlement_list": [ { "totaltip_amount": 0, "response_code": "0060", "second_settlement_flag": false, "batch_group": "BNI_CREDIT", "settlement_host_date": "1129", "mid": "123456789012345", "number_of_sale": 4, "message": "SETTLEMENT APPROVED.", "batch_num": 1, "number_oftip": 0, "tid": "12345672", "nii": "002", "container_env_name": "docker", "total_sale_base_amount": 57100, "total_refund_base_amount": 0, "number_of_refund": 0, "settlement_host_time": "205518" } ]
```

# G. Void Transaction

This API is used for the Void Transaction Process.

<table><tr><td>Path</td><td colspan="2">/MmCoreCdcpHost/v1/void/void_trx</td></tr><tr><td>Method</td><td colspan="2">POST</td></tr><tr><td rowspan="3">Header</td><td>Key</td><td>Value</td></tr><tr><td>Authorization</td><td>JWT Token from Login response</td></tr><tr><td>hit-from</td><td>Value is same of Login request</td></tr></table>

# I. Request

Param of body request for Void Transaction Process.

<table><tr><td>Param</td><td>Field Requirement</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>device_timestamp</td><td>M</td><td>String</td><td>13</td><td>Device time when the request is made, in Unix Timestamp format.</td></tr><tr><td>invoice_num</td><td>M</td><td>String</td><td>10</td><td>Transaction invoice number to be voided</td></tr><tr><td>pass_hash</td><td>M</td><td>String</td><td>64</td><td>Password hash for cancellation request authentication.</td></tr><tr><td>pos_cloud_pointer</td><td>O</td><td>String</td><td>255</td><td>Cloud identifier for POS</td></tr><tr><td>pos_request_type</td><td>O</td><td>String</td><td>1</td><td>Request type from POS</td></tr><tr><td>settlementsessio n_num</td><td>M</td><td>Integer</td><td>≤5</td><td>Transaction settlement session number, usually in numeric format.</td></tr></table>

```txt
JSON   
Example of Request Body : { "device_timestamp": "1690216147748", "invoice_num": "252", "pass_hash": "f1ec3bd161403198ee514480fb926e4e36316f846097f2ddcbcb242451e45610", "pos_cloud_pointer": "", "pos_request_type": "1", "settlement_session_num": 0 }
```

# II. Response

Below is the param of body response for Void Transaction Process.

<table><tr><td>Param</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>response_code</td><td>String</td><td>4</td><td>Response code for indicate execution status</td></tr><tr><td>is_debit_flag</td><td>Boolean</td><td>1</td><td>Indicator of whether the transaction is void</td></tr><tr><td>card expiry_date</td><td>String</td><td>4</td><td>Card expiration date in MMYY format</td></tr><tr><td>card_holder_name</td><td>String</td><td>26</td><td>Cardholder's name as stated on the card</td></tr><tr><td>batch_group</td><td>String</td><td>20</td><td>Related transaction batch group</td></tr><tr><td>trx_host_date</td><td>String</td><td>4</td><td>Transaction host date in format MMDD</td></tr><tr><td>mid</td><td>String</td><td>15</td><td>Merchant ID associated with the transaction</td></tr><tr><td>void_host_date</td><td>String</td><td>4</td><td>Information about void host date</td></tr><tr><td>tid</td><td>String</td><td>8</td><td>Terminal ID used for transaction</td></tr><tr><td>trx_host_time</td><td>String</td><td>6</td><td>Transaction host time in formas HHMMSS</td></tr><tr><td>invoice_num</td><td>String</td><td>10</td><td>Invoice number of the transaction that was voided</td></tr><tr><td>base_amount</td><td>Integer</td><td>10</td><td>Transaction amount that was voided</td></tr><tr><td>approval_code</td><td>String</td><td>6</td><td>Approval code for void transaction</td></tr><tr><td>void_host_time</td><td>String</td><td>6</td><td>Void transaction processing time at the host in HHMMSS format</td></tr><tr><td>midware_timestamp</td><td>String</td><td>13</td><td>Middleware response time in Unix Timestamp format</td></tr><tr><td>message</td><td>String</td><td>50</td><td>Message related to the processing result (e.g.: "VOID APPROVED.")</td></tr><tr><td>batch_num</td><td>String</td><td>6</td><td>Associated transaction batch number</td></tr><tr><td>version</td><td>Object</td><td>10</td><td>Version Information System</td></tr><tr><td>crypto_ver</td><td>String</td><td>10</td><td>The version of the security system used</td></tr><tr><td>cdcP_ver</td><td>String</td><td>12</td><td>The version of CDCP (Credit Debit Card Processing) used</td></tr><tr><td>rrn</td><td>String</td><td>50</td><td>Retrieval Reference Number (RRN) for void transaction.</td></tr><tr><td>acquirer_name</td><td>String</td><td></td><td>Name of acquirer</td></tr><tr><td>container_env_name</td><td>String</td><td>50</td><td>The name of the environment where the middleware API is running</td></tr><tr><td>print Receipt_mercant_name</td><td>String</td><td>20</td><td>Merchant name to be printed on the void receipt</td></tr><tr><td>bin_result</td><td>String</td><td>50</td><td>Result of BIN (Bank Identification Number) identification</td></tr><tr><td>print Receipt_addrline_2</td><td>String</td><td>50</td><td>Second line of the merchant address to be printed on the receipt</td></tr><tr><td>print Receipt_addrline_1</td><td>String</td><td>10</td><td>First line of the merchant address to be printed on the receipt</td></tr><tr><td>status</td><td>String</td><td>4</td><td>Final status of the request</td></tr></table>

```txt
JSON Example Response of Void Transaction : { "response_code": "0031", "is_debit_flag": false,
```

```txt
"card expiry date": "2612",  
"card_holder_name": "JUMADI JANJAYA",  
"batch_group": "BNI_CREDIT",  
"trx_host_date": "0724",  
"mid": "111101234012100",  
"void_host_date": "0724",  
"tid": "20000120",  
"trx_host_time": "232540",  
"invoice_num": "000252",  
"base_amount": 1000,  
"approval_code": "948014",  
"void_host_time": "232907",  
"midiware_timestamp": "1690216147",  
"message": "VOID APPROVED.",  
"batch_num": "000010",  
"version": {  
    "crypto_ver": "v1.5.0",  
    "cdcp_ver": "v1.0.3"  
},  
"rrn": "000000000149",  
"acquirer_name": "BANK NEGARA INDONESIA",  
"container_env_name": "cz-stag.dc.sword.docker",  
"masked.pan": "488950****1913",  
"print Receipt merchant_name": "Vins Shop",  
"bin_result": "VISA_BIN1",  
"print Receipt_address_line_2": "Bandung",  
"print Receipt address line_1": "Jalan Sunda No.11",  
"status": "OK"
```

# H. Reversal Transaction

This API is used for the Reversal Transaction.

<table><tr><td>Path</td><td colspan="2">/MmCoreCdcpHost/v1/void/reversal</td></tr><tr><td>Method</td><td colspan="2">POST</td></tr><tr><td rowspan="3">Header</td><td>Key</td><td>Value</td></tr><tr><td>Authorization</td><td>JWT Token from Login response</td></tr><tr><td>hit-from</td><td>Value is same of Login request</td></tr></table>

# I. Request

Param of body request for Reversal Transaction Process.

<table><tr><td>Param</td><td>Field</td><td>Data type</td><td>Maximum</td><td>Description</td></tr><tr><td></td><td>Requirement</td><td></td><td>Length</td><td></td></tr><tr><td>device_timestamp</td><td>M</td><td>String</td><td>13</td><td>Device time when the request is made, in Unix Timestamp format.</td></tr><tr><td>invoice_num</td><td>M</td><td>String</td><td>≤10</td><td>Transaction Invoice Number</td></tr><tr><td>settlementsessio n_num</td><td>M</td><td>Integer</td><td>≤5</td><td>Transaction settlement session number, usually in numeric format.</td></tr></table>

```txt
JSON   
Example of Request Body : { "device_timestamp": "1732893113164", "invoice_num": "12345678", "settlement_session_num": 0 }
```

# II. Response

Below is the param of body response for Reversal Transaction Process.

<table><tr><td>Param</td><td>Data type</td><td>Maximum Length</td><td>Description</td></tr><tr><td>response_code</td><td>String</td><td>4</td><td>Response code to indicate execution status</td></tr><tr><td>container_en_v_name</td><td>String</td><td>50</td><td>The name of the environment where the middleware API is running</td></tr><tr><td>midware_time_stamp</td><td>String</td><td>13</td><td>Middleware response time in Unix Timestamp format.</td></tr><tr><td>message</td><td>String</td><td>50</td><td>Message related to the result of the process (e.g., "SUCCEED TO GET ALL SUCCESS VOID LIST")</td></tr><tr><td>version</td><td>Object</td><td>-</td><td>Information about version</td></tr><tr><td>crypto_version</td><td>String</td><td>10</td><td>Version of the encryption library used</td></tr><tr><td>cdc p ver</td><td>String</td><td>10</td><td>The version of CDCP (Credit Debit Card Processing) used</td></tr><tr><td>status</td><td>String</td><td>10</td><td>Final status of the request</td></tr></table>

```txt
JSON   
Example of Response Reversal Transaction : { "response_code": "0000", "container_env_name": "docker", "midiware_timestamp": "1751257925", "message": "reversal success", "version": { "crypto_version": "v1.5.0", "cdcp_ver": "v1.0.3" }, "status": "OK" }
```

# 6. Response Code List

# I. Response Code List Host

This response code is a specific code used by the Host system to indicate the status or outcome of a transaction or request processed within the system. It helps ensure that communication between services remains clear and consistent.

<table><tr><td>Code</td><td>Description</td></tr><tr><td>00</td><td>Success</td></tr><tr><td>01</td><td>Refer to card issuer</td></tr><tr><td>02</td><td>Refer to card issuer, special condition</td></tr><tr><td>03</td><td>Invalid merchant or service provider</td></tr><tr><td>04</td><td>Pick up card</td></tr><tr><td>05</td><td>Do not honor</td></tr><tr><td>06</td><td>Error</td></tr><tr><td>07</td><td>Pick Up Card, Special Condition (Other Than Lost/Stolen)</td></tr><tr><td>10</td><td>Partial Approval-Private Label</td></tr><tr><td>11</td><td>VIP Normal</td></tr><tr><td>12</td><td>Invalid Transaction</td></tr><tr><td>13</td><td>Invalid Amount (Currency conversion field overflow, Visa cash-invalid load amount)</td></tr><tr><td>14</td><td>Invalid account number (no such number)</td></tr><tr><td>15</td><td>No such issuer</td></tr><tr><td>19</td><td>Re-enter Transaction</td></tr><tr><td>21</td><td>No Action Taken (unable to back out prior transaction)</td></tr><tr><td>25</td><td>Unable to locate record in file, or account number is missing from the inquiry/No Terminal Record</td></tr><tr><td>28</td><td>File is temporarily unavailable</td></tr><tr><td>30</td><td>Format Error</td></tr><tr><td>33</td><td>Expired Card</td></tr><tr><td>34</td><td>Suspected Fraud</td></tr><tr><td>35</td><td>Card Acceptor Contact Acquirer</td></tr><tr><td>36</td><td>Restricted Card</td></tr><tr><td>37</td><td>Card Acceptor Contact Acquirer</td></tr><tr><td>38</td><td>Allowable PIN Tries Exceeded</td></tr><tr><td>39</td><td>No Credit Account</td></tr><tr><td>40</td><td>Requested Function Not Supported</td></tr><tr><td>41</td><td>Pickup Card (Lost Card)</td></tr><tr><td>43</td><td>Pickup Card (Stolen Card)</td></tr><tr><td>51</td><td>Insufficient funds</td></tr><tr><td>52</td><td>No Checking Account</td></tr><tr><td>53</td><td>No Savings Account</td></tr><tr><td>54</td><td>Expired Card</td></tr><tr><td>55</td><td>Incorrect PIN</td></tr><tr><td>57</td><td>Transaction not permitted to cardholder</td></tr><tr><td>58</td><td>Transaction not allowed at terminal</td></tr><tr><td>61</td><td>Activity Amount Limit Exceeded</td></tr><tr><td>62</td><td>Restricted Card (for example, In Country Exclusion Table)</td></tr><tr><td>63</td><td>Security violation</td></tr><tr><td>65</td><td>Activity Count Limit Exceeded</td></tr><tr><td>75</td><td>Allowed Number of PIN-entry Tries Exceeded</td></tr><tr><td>76</td><td>Unable to locate previous message (no match on Retrieval Reference Number)</td></tr><tr><td>77</td><td>Previous message located for a repeat or reversal, but repeat or reversal data are inconsistent with original message</td></tr><tr><td>80</td><td>Invalid date (for use in private label transaction ang check acceptance transactions)</td></tr><tr><td>81</td><td>PIN cryptographic error found (error found by VIC security module during PIN decryption)</td></tr><tr><td>82</td><td>Incorrect CVV/iCVV</td></tr><tr><td>83</td><td>Unable to verify PIN</td></tr><tr><td>84</td><td>Time Limit</td></tr><tr><td>85</td><td>No Reason to decline a request for account number verification or address verification</td></tr><tr><td>91</td><td>Issuer unavailable or switch unoperative (STIP not applicable or available for this transaction)</td></tr><tr><td>92</td><td>Destination cannot be found for routing</td></tr><tr><td>93</td><td>Transaction cannot be completed, violation of law</td></tr><tr><td>94</td><td>Duplicate Transmission</td></tr><tr><td>95</td><td>Reconciliation Error, Request For Batch Transfer</td></tr><tr><td>96</td><td>System Malfunction</td></tr><tr><td>N0</td><td>Force STIP</td></tr><tr><td>N7</td><td>Decline for CVV2 failure</td></tr></table>

# II. Response Code List Middleware

This response code is a specific code used by the middleware system to indicate the status or outcome of a transaction or request processed within the system. It helps ensure that communication between services remains clear and consistent.

<table><tr><td>Code</td><td>Description</td></tr><tr><td>0020</td><td>SALE APPROVED.</td></tr><tr><td>0021</td><td>REVERSAL SUCCESS.</td></tr><tr><td>0030</td><td>SUCCEED TO GET ALL SUCCESS SALE LIST.</td></tr><tr><td>0031</td><td>VOID APPROVED.</td></tr><tr><td>0032</td><td>SUCCEED TO GET ALL SUCCESS REFUND LIST.</td></tr><tr><td>0033</td><td>SUCCEED TO GET ALL SUCCESS VOID LIST.</td></tr><tr><td>0034</td><td>SUCCEED TO GET ALL SUCCESS TRANSACTION LIST.</td></tr><tr><td>0036</td><td>SUCCEED TO GET TRANSACTION HISTORY.</td></tr><tr><td>0037</td><td>SUCCEED TO GET TRANSACTION SUMMARY.</td></tr><tr><td>0038</td><td>PAYMENT SUCCESS.</td></tr><tr><td>0040</td><td>FIRST COPY.</td></tr><tr><td>0041</td><td>DUPLICATE COPY.</td></tr><tr><td>0050</td><td>SALE INVOICE EXIST.</td></tr><tr><td>0051</td><td>VOID INVOICE EXIST.</td></tr><tr><td>0052</td><td>REFUND INVOICE EXIST.</td></tr><tr><td>0060</td><td>SETTLEMENT APPROVED.</td></tr><tr><td>0061</td><td>SETTLEMENT PROCESS DONE.</td></tr><tr><td>0070</td><td>SUCCEED TO GET BALANCE AMOUNT.</td></tr><tr><td>0080</td><td>INQUIRY SUCCESS.</td></tr><tr><td>0090</td><td>SUCCEED TO GET SUCCESS SETTLEMENT LIST.</td></tr><tr><td>00A0</td><td>CHECK PROCESS SUCCESS.</td></tr><tr><td>00B0</td><td>SUCCEED TO SUBMIT CUSTOMER SIGNATURE.</td></tr><tr><td>00C0</td><td>SUCCEED TO GET PRINT RECEIPT.</td></tr><tr><td>00D0</td><td>REVERSAL SUCCESS.</td></tr><tr><td>00E0</td><td>POS CLOUD POINTER ALREADY EXIST.</td></tr><tr><td>0A90</td><td>CUSTOMER SIGNATURE IS EMPTY, CUSTOMER SIGNATURE IS MANDATORY.</td></tr><tr><td>0A91</td><td>CUSTOMER SIGNATURE = NULL, CUSTOMER SIGNATURE IS MANDATORY.</td></tr><tr><td>0B00</td><td>JSON REQUEST IS NOT GOOD.</td></tr><tr><td>0B10</td><td>JSON STRING IS NOT GOOD.</td></tr><tr><td>0C00</td><td>USERNAME IS EMPTY, USERNAME IS MANDATORY.</td></tr><tr><td>0C01</td><td>USERNAME = NULL, USERNAME IS MANDATORY.</td></tr><tr><td>0C10</td><td>password IS EMPTY, PASSWORD IS MANDATORY.</td></tr><tr><td>0C11</td><td>password = NULL, PASSWORD IS MANDATORY.</td></tr><tr><td>0C20</td><td>DEVICE TIMESTAMP IS EMPTY, DEVICE TIMESTAMP IS MANDATORY.</td></tr><tr><td>0C21</td><td>DEVICE TIMESTAMP = NULL, DEVICE TIMESTAMP IS MANDATORY.</td></tr><tr><td>0C30</td><td>AUTHORIZATION IS EMPTY, AUTHORIZATION IS MANDATORY.</td></tr><tr><td>0C31</td><td>AUTHORIZATION = NULL, AUTHORIZATION IS MANDATORY.</td></tr><tr><td>0C40</td><td>DEVICE ID IS EMPTY, DEVICE ID IS MANDATORY.</td></tr><tr><td>0C41</td><td>DEVICE ID = NULL, DEVICE ID IS MANDATORY.</td></tr><tr><td>0C50</td><td>BASE AMOUNT IS EMPTY, BASE AMOUNT IS MANDATORY.</td></tr><tr><td>0C51</td><td>BASE AMOUNT = NULL, BASE AMOUNT IS MANDATORY.</td></tr><tr><td>0C60</td><td>ENTRY MODE IS EMPTY, ENTRY MODE IS MANDATORY.</td></tr><tr><td>0C61</td><td>ENTRY MODE = NULL, ENTRY MODE IS MANDATORY.</td></tr><tr><td>0C62</td><td>ENTRY MODE LENGTH ISSUED.</td></tr><tr><td>0C70</td><td>INVOICE NUMBER IS EMPTY, INVOICE NUMBER IS MANDATORY.</td></tr><tr><td>0C71</td><td>INVOICE NUMBER = NULL, INVOICE NUMBER IS MANDATORY.</td></tr><tr><td>0C80</td><td>APPROVAL CODE IS EMPTY, APPROVAL CODE IS MANDATORY.</td></tr><tr><td>0C81</td><td>APPROVAL CODE = NULL, APPROVAL CODE IS MANDATORY.</td></tr><tr><td>0C90</td><td>RRN IS EMPTY, RRN IS MANDATORY.</td></tr><tr><td>0C91</td><td>RRN = NULL, RRN IS MANDATORY.</td></tr><tr><td>0CA0</td><td>CUSTOMER SIGNATURE IS EMPTY, CUSTOMER SIGNATURE IS MANDATORY.</td></tr><tr><td>0CA1</td><td>CUSTOMER SIGNATURE = NULL, CUSTOMER SIGNATURE IS MANDATORY.</td></tr><tr><td>0CB0</td><td>CLIENT TIMITESTAMP IS EMPTY, CLIENT TIMITESTAMP IS MANDATORY.</td></tr><tr><td>0CB1</td><td>CLIENT TIMITESTAMP = NULL, CLIENT TIMITESTAMP IS MANDATORY.</td></tr><tr><td>0CC0</td><td>TOPUP INVOICE NUMBER IS EMPTY, TOPUP INVOICE NUMBER IS MANDATORY.</td></tr><tr><td>0CC1</td><td>TOPUP INVOICE NUMBER = NULL, TOPUP INVOICE NUMBER IS MANDATORY.</td></tr><tr><td>0CD0</td><td>PRODUCT CODE IS EMPTY, PRODUCT CODE IS MANDATORY.</td></tr><tr><td>0CD1</td><td>PRODUCT CODE = NULL, PRODUCT CODE IS MANDATORY.</td></tr><tr><td>0CF0</td><td>PAYMENT METHOD IS EMPTY, PAYMENT METHOD IS MANDATORY.</td></tr><tr><td>0CF1</td><td>PAYMENT METHOD = NULL, PAYMENT METHOD IS MANDATORY.</td></tr><tr><td>0CF2</td><td>PAYMENT METHOD NOT ALLOWED.</td></tr><tr><td>0CG0</td><td>CARD ISSUER ID IS EMPTY, CARD ISSUER ID IS MANDATORY.</td></tr><tr><td>0CG1</td><td>CARD ISSUER ID = NULL, CARD ISSUER ID IS MANDATORY.</td></tr><tr><td>0CH0</td><td>BATCH GROUP ID IS EMPTY, BATCH GROUP ID IS MANDATORY.</td></tr><tr><td>0CH1</td><td>BATCH GROUP ID = NULL, BATCH GROUP ID IS MANDATORY.</td></tr><tr><td>0CI0</td><td>BATCH NUMBER IS EMPTY, BATCH NUMBER IS MANDATORY.</td></tr><tr><td>0CI1</td><td>BATCH NUMBER = NULL, BATCH NUMBER IS MANDATORY.</td></tr><tr><td>0CJ0</td><td>BATCH GROUP NAME IS EMPTY, BATCH GROUP NAME IS MANDATORY.</td></tr><tr><td>0CJ1</td><td>BATCH GROUP NAME = NULL, BATCH GROUP NAME IS MANDATORY.</td></tr><tr><td>0CK0</td><td>MODE IS EMPTY, MODE IS MANDATORY.</td></tr><tr><td>0CK1</td><td>MODE = NULL, MODE IS MANDATORY.</td></tr><tr><td>0CL0</td><td>SETTLEMENT SESSION NUMBER IS EMPTY, SETTLEMENT SESSION NUMBER IS MANDATORY.</td></tr><tr><td>0CL1</td><td>SETTLEMENT SESSION NUMBER = NULL, SETTLEMENT SESSION NUMBER IS MANDATORY.</td></tr><tr><td>0CM0</td><td>POS CLOUD POINTER IS EMPTY, POS CLOUD POINTER IS MANDATORY.</td></tr><tr><td>0CM1</td><td>POS CLOUD POINTER = NULL, POS CLOUD POINTER IS MANDATORY.</td></tr><tr><td>0CN0</td><td>OPEN STORE TIMITAMP IS EMPTY, OPEN STORE TIMITAMP IS MANDATORY.</td></tr><tr><td>0CN1</td><td>OPEN STORE TIMITAMP = NULL, OPEN STORE TIMITAMP IS MANDATORY.</td></tr><tr><td>0CN2</td><td>OPEN STORE TIMITAMP IS GREATER.</td></tr><tr><td>0CO0</td><td>CLOSE STORE TIMITAMP IS EMPTY, CLOSE STORE TIMITAMP IS MANDATORY.</td></tr><tr><td>0CO1</td><td>CLOSE STORE TIMITAMP = NULL, CLOSE STORE TIMITAMP IS MANDATORY.</td></tr><tr><td>0CP0</td><td>BALANCE INQUIRY TYPE IS EMPTY, BALANCE INQUIRY TYPE IS MANDATORY.</td></tr><tr><td>0CP1</td><td>BALANCE INQUIRY TYPE = NULL, BALANCE INQUIRY TYPE IS MANDATORY.</td></tr><tr><td>0D00</td><td>USERNAME NOT FOUND.</td></tr><tr><td>0D10</td><td>password NOT MATCH.</td></tr><tr><td>0D20</td><td>BANK ID NOT FOUND.</td></tr><tr><td>0E00</td><td>SQL EXCEPTION.</td></tr><tr><td>0E01</td><td>SQL CLASS NOT FOUND.</td></tr><tr><td>0E10</td><td>FAILED TO SAVE KSN AND IPEK INTO DATABASE.</td></tr><tr><td>0F00</td><td>FAILED TO GENERATETOKEN.</td></tr><tr><td>0F10</td><td>CANNOT GET USERNAME, YOURTOKEN IS BAD.</td></tr><tr><td>0F20</td><td>THIS USER NOT-login YET, PLEASE login.</td></tr><tr><td>0F30</td><td>TOKEN EXPIRED, PLEASE login.</td></tr><tr><td>0F40</td><td>VALIDATION_FAILED, PLEASE login.</td></tr><tr><td>0G00</td><td>DEVICE ALREADY REGISTERED.</td></tr><tr><td>0G01</td><td>DEVICE ID NOT REGISTERED YET.</td></tr><tr><td>0G02</td><td>THIS DEVICE IS NOT BELONG TO YOUR MERCHANT.</td></tr><tr><td>0H00</td><td>THIS BATCH GROUP NOT FOUND ON THIS USERNAME.</td></tr><tr><td>0H01</td><td>THIS BATCH GROUP NOT FOUND.</td></tr><tr><td>0H10</td><td>TID NOT FOUND.</td></tr><tr><td>0I00</td><td>PINBLOCK DATA NOT COMPLETE.</td></tr><tr><td>0I01</td><td>PIN KSN LENGTH ISSUED.</td></tr><tr><td>0I02</td><td>PINBLOCK DECRYPT PROCESS Failed.</td></tr><tr><td>0I10</td><td>TRACK 2 DATA NOT COMPLETE.</td></tr><tr><td>0I11</td><td>TRACK KSN LENGTH ISSUED.</td></tr><tr><td>0I12</td><td>TRACK 2 DATA DECRYPT PROCESS Failed.</td></tr><tr><td>0I13</td><td>PAN NOT COMPLETE.</td></tr><tr><td>0I20</td><td>EMV REQUEST DATA NOT COMPLETE.</td></tr><tr><td>0I21</td><td>EMV KSN LENGTH ISSUED.</td></tr><tr><td>0I22</td><td>EMV REQUEST DATA DECRYPT PROCESS Failed.</td></tr><tr><td>0I30</td><td>AMOUNT DATA NOT COMPLETE.</td></tr><tr><td>0I31</td><td>AMOUNT KSN LENGTH ISSUED.</td></tr><tr><td>0I32</td><td>AMOUNT DECRYPT PROCESS Failed.</td></tr><tr><td>0I41</td><td>GENERAL KSN LENGTH ISSUED.</td></tr><tr><td>0IA0</td><td>SECRET KEY DATA NOT COMPLETE.</td></tr><tr><td>0J00</td><td>ONLY ACCEPT MAGSTRIPPE, CONTACTLESS OR CHIP CARD TRANSACTION.</td></tr><tr><td>0J01</td><td>ONLY ACCEPT CHIP CARD TRANSACTION.</td></tr><tr><td>0J10</td><td>INVOICE NUMBER ALREADY USE, PLEASE USE ANOTHER INVOICE NUMBER.</td></tr><tr><td>0K00</td><td>TRACK 2 DATA HASH NOT MATCH.</td></tr><tr><td>0K01</td><td>TRACK 2 DATA FORMAT ISSUED.</td></tr><tr><td>0K10</td><td>PAN HASH NOT MATCH.</td></tr><tr><td>0K20</td><td>BASE AMOUNT HASH NOT MATCH.</td></tr><tr><td>0K30</td><td>SECRET KEY NOT MATCH.</td></tr><tr><td>0K40</td><td>KSN INDEX NOT MATCH.</td></tr><tr><td>0L00</td><td>NO BIN RANGE MATCH FOR THIS CARD.</td></tr><tr><td>0M00</td><td>TRANSACTION CHANNEL NOT FOUND.</td></tr><tr><td>0M10</td><td>BATCH GROUP NOT FOUND IN TRANSACTION CHANNEL TABLE.</td></tr><tr><td>0M20</td><td>BANK ID NOT FOUND IN BATCH GROUP TABLE.</td></tr><tr><td>0M21</td><td>BANK ID NOT FOUND IN BANK TABLE.</td></tr><tr><td>ON00</td><td>THERE IS NO PINBLOCK KEY, PLEASE DOWNLOAD PINBLOCK KEY FIRST.</td></tr><tr><td>OP00</td><td>RESPONSE CODE FROM BANK NOT APPROVED.</td></tr><tr><td>OP01</td><td>RESPONSE CODE FROM BANK IS NULL.</td></tr><tr><td>OP10</td><td>BANK HOST UNREACHABLE.</td></tr><tr><td>OP11</td><td>HOST UNREACHABLE.</td></tr><tr><td>OP20</td><td>FAILED TO SEND ISO8583MESSAGE TO BANK.</td></tr><tr><td>OP21</td><td>FAILED TO SENDMESSAGE TO HOST.</td></tr><tr><td>OP30</td><td>HOST RESPONSE = NULL.</td></tr><tr><td>OP31</td><td>HOST RESPONSE CODE = NULL.</td></tr><tr><td>OP32</td><td>HOST RESPONSE CODE NOT OK.</td></tr><tr><td>OP33</td><td>HOST RESPONSE DATA = NULL.</td></tr><tr><td>OQ00</td><td>THERE IS NO MODULE FOR THIS BANK ACQUIRER.</td></tr><tr><td>OR00</td><td>INVOICE NOT FOUND.</td></tr><tr><td>OR10</td><td>THERE IS NO TRANSACTION IN THIS BATCH.</td></tr><tr><td>OR20</td><td>THERE IS NO BATCH GROUP IN THIS USER.</td></tr><tr><td>OR30</td><td>BATCH EMPTY.</td></tr><tr><td>OR40</td><td>POS CLOUD POINTER NOT EXISTS.</td></tr><tr><td>OS00</td><td>TLE KEY NOT COMPLETE, PLEASE DO TLE DOWNLOAD FIRST.</td></tr><tr><td>OT00</td><td>THIS IS TRANSACTION WITH PIN, NO NEED SIGNATURE.</td></tr><tr><td>OT10</td><td>NEED CUSTOMER SIGNATURE.</td></tr><tr><td>OU00</td><td>BATCH GROUP MID NOT REGISTER YET.</td></tr><tr><td>OU10</td><td>MASTER MID NOT REGISTER YET.</td></tr><tr><td>OU11</td><td>MASTER MID DATA IS INCOMPLETE.</td></tr><tr><td>OV00</td><td>BANK MDR NOT DEFINE YET.</td></tr><tr><td>OV10</td><td>MERCHANT MDR NOT DEFINE YET.</td></tr><tr><td>OV11</td><td>MERCHANT ADMIN FEE NOT DEFINE YET.</td></tr><tr><td>OV12</td><td>ADMIN FEE NOT DEFINE YET.</td></tr><tr><td>OW00</td><td>TRANSACTION AMOUNT TOO SMALL.</td></tr><tr><td>OW10</td><td>TRANSACTION AMOUNT TOO BIG.</td></tr><tr><td>0W20</td><td>INSUFFICIENT BALANCE AMOUNT</td></tr><tr><td>0W30</td><td>AMOUNT ZERO NOT ALLOWED.</td></tr><tr><td>0W40</td><td>THIS IS INSTANT DISBURSE TRANSACTION. BASE AMOUNT MUST BIGGER THAN 20000 RUPIAH.</td></tr><tr><td>0X00</td><td>THERE IS TRANSACTION PENDING, PLEASE TRY AGAIN.</td></tr><tr><td>0X10</td><td>ALREADY HAVE EXISTING INQUIRY, PROCESS THIS TOPUP FIRST.</td></tr><tr><td>0Y00</td><td>KSN INDEX ALREADY USE, PLEASE TRY AGAIN.</td></tr><tr><td>0Z00</td><td>THIS MERCHANT NOT REGISTERED ON DEPOSIT SYSTEM.</td></tr><tr><td>0Z10</td><td>THERE IS NO TOPUP UNIQUE TO ABORT.</td></tr><tr><td>A000</td><td>DUKPT ISSUE.</td></tr><tr><td>A100</td><td>THIS MODE NOT SUPPORT YET.</td></tr><tr><td>A200</td><td>LOGO STRING IS EMPTY.</td></tr><tr><td>A300</td><td>SETTLEMENT HISTORY IS EMPTY.</td></tr><tr><td>A400</td><td>THIS TRX TYPE NOT ACTIVATED YET.</td></tr><tr><td>A500</td><td>VOID NOT ALLOW FOR POS PAYMENT.</td></tr><tr><td>A600</td><td>CREDIT DEBIT CARD PRESENT TRANSACTION DISABLE.</td></tr><tr><td>A610</td><td>QR PAYMENT SWITCHING TRANSACTION DISABLE.</td></tr><tr><td>A700</td><td>THERE IS NO PENDING REVERSAL.</td></tr><tr><td>A800</td><td>TIMESTAMP RANGE IS TOO BIG.</td></tr><tr><td>A900</td><td>REVERSAL Failed TO SEND ISO8583MESSAGE TO BANK.</td></tr><tr><td>A901</td><td>REVERSAL RESPONSE CODE FROM BANK IS NULL.</td></tr><tr><td>A902</td><td>REVERSAL RESPONSE CODE FROM BANK NOT APPROVED.</td></tr><tr><td>AA00</td><td>POS TYPE AND POS REQUEST TYPE NOT SAME.</td></tr><tr><td>AA10</td><td>POS CLOUD POINTER ALREADY USED.</td></tr><tr><td>DEFAULT</td><td>NOT DEFINE RESPONSE CODE.</td></tr></table>

# 7. References

Below is a list of online repositories that can be used as additional references for implementing CDCP API integration into the merchant's system.

https://github.com/fikriCashlez/sampelcodeapi-cdcp

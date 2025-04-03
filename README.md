# **Issue**:

I needed to fetch data from a test API endpoint but JAVA caould not verify the SSL certificate.
I had to add the SSL certificate to the Java keystore.
Solution:
Java that is run via IntelliJ keeps the keystore at C:\Users\Hossien\.jdks\openjdk-22.0.2\lib\security.
I had to add the certificate to the keystore using the following command:
```
keytool -importcert -file myCA.crt -alias myCA -keystore "C:\Users\Hossien\.jdks\openjdk-22.0.2\lib\security\cacerts" -storepass changeit
```
But before it, I had to export the certificate from the browser. You can find how to do it by just googling.

# **HTTP vs HTTPs**:
For now I am running my james server with HTTP. Later I need to change it to HTTPs and I need to generate an SSL certificate.
The SSL certificate must be added to my keystore ofcourse.
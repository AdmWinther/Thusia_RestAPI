# **Issue**:
Error Message: PKIX path building failed: sun.security.provider.certpath.SunCertPathBuilderException: unable to find valid certification path to requested target or

This error means your Spring Boot application doesn't trust the SSL certificate of the server it's trying to connect to.

I needed to fetch data from a test API endpoint but JAVA caould not verify the SSL certificate.
it also happened when backend was trying to fetch user data from SuiteCRM API.
I had to add the SSL certificate to the Java keystore.
Solution:
Java that is run via IntelliJ keeps the keystore at C:\Users\Hossien\.jdks\openjdk-22.0.2\lib\security.
I had to add the certificate to the keystore using the following command:
```
keytool -importcert -file ./fullchain.pem -alias myCA -keystore "C:\Users\admwi\.jdks\ms-17.0.16\lib\security\cacerts" -storepass changeit
```

in docker image, I need to use the following command:
```
keytool -import -trustcacerts -alias myserver -file /certificates/fullchain.pem -cacerts -storepass changeit -noprompt
```
IMPORTANT: for docker image, you need to restart the container after adding the certificate to the keystore.

But before it, I had to export the certificate from the browser. You can find how to do it by just googling.

# **HTTP vs HTTPs**:
For now I am running my james server with HTTP. Later I need to change it to HTTPs and I need to generate an SSL certificate.
The SSL certificate must be added to my keystore ofcourse.


<h1>Dockerize Rest API Project</h1>
<h2>Setup Java Environment</h2>
I had java on my machine as a part of IntelliJ installation but when I run "java -version" in the terminal, it says command not found.
So I need to add java to my PATH in Environment Variables. Using IntelliJ > File > Project Structure > Project, I found my JDK location, then I added it to my PATH. (including \bin at the end)
I also needed to add JAVA_HOME variable in Environment Variables and set it to my JDK location. This time withot \bin at the end.

<h2>Setup Maven</h2>
I had maven on my machine as a part of IntelliJ installation but when I run "mvn -version" in the terminal, it says command not found.
So I need to add maven to my PATH in Environment Variables. So first I downloaded binary .zip file from maven from https://maven.apache.org/
Then I extracted it to C:\Program Files\Apache\maven
Then I added C:\Program Files\Apache\maven\bin to my PATH in Environment Variables. Remember to include \bin at the end.
I also needed to add M2_HOME variable in Environment Variables and set it to C:\Program Files\Apache\maven (without \bin at the end)

Now we have both Java and maven installed and configured.
We now need to make the JAR file of our project.

<h2>Make JAR file</h2>
In terminal, I navigated to my project directory and ran the following command:
```
mvn clean package -DskipTests
```
What does it do?
- mvn: runs maven
- clean: cleans the target directory
- package: packages the project into a JAR file
- -DskipTests: skips the tests like unit tests.

Now the JAR file is created in the target directory of my project. to run it I can use the following command:
```
java -jar target\RestAPI.jar --spring.profiles.active=local
```
or
```
java -jar target\RestAPI.jar --spring.profiles.active=prod
```
When Java makes the JAR file, it names it as <artifactId>-<version>.jar. to give it a custom name, I can add the following to my pom.xml file under the <build> tag:
```
<finalName>ThusiaRestApi</finalName>
```

<h2>Make Dockerfile</h2>
The docker file is using eclipse-temurin:21 as the base image. This image has java 21 installed.
Then it copies the JAR file from the target directory to the /app directory in the container
Then it sets the working directory to /app
Then it exposes port 8080

<h2>Run application with local or prod profile</h2>
to run the container with local profile, I can use the following command:
```
docker run -p 8080:8080 -e spring.profiles.active=local theImageName
```
to run the container with prod profile, I can use the following command:
```
docker run -p 8080:8080 -e spring.profiles.active=prod theImageName
```

<h2>Pass environment variables to the container</h2>
I need to pass some parameters as Env. Variables when I run the container.
Lets say I want to pass CRM_TOKEN as an Env. variable. This parameter used to be a variable in application.properties.
Define placeholders in application-prod.properties:
```
external.api.token=${MY_TOKEN}
```
Then I can pass the variable when running the container:
```
docker run -p 8080:8080 -e spring.profiles.active=prod -e MY_TOKEN=theTokenValue theImageName
``` 
Now Spring Boot will try to resolve ${MY_TOKEN} from:
    1-Environment variables (like -e MY_TOKEN=xxxx)
    2-System properties (-DMY_TOKEN=xxxx)
    3-application.properties (fallback if you want a default)
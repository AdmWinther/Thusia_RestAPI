# Description: This script builds the Spring Boot application and runs it with the 'prod' profile.
# Author: Adam Winther

# First clean and package the application using Maven
#This:
 #Cleans previous builds.
 #Compiles your project.
 #Produces a jar in target/.
mvn clean package

# Then make the JAR file and run it with the 'prod' profile
#java -jar target/ThusiaRestApi.jar --spring.profiles.active=prod

# This is just a test. I do not need to build the Docker file. in fact, it only should upload the JAR file to S3.
#Build the docker image
#docker build -t thusia_rest_api:latest .

# This is just a test. I do not need to run the Docker build but I just want to test it. in fact, it only should uplaoded to S3.
#docker run --name rest --rm -p 8080:8080 -e TEST_ENV_VAR=kiir -e spring.profiles.active=prod thusia_rest_api

# Send the file to AWS S3 bucket
aws s3 cp target/ThusiaRestApi.jar s3://james.ec2.bucket/Rest_API_JARs/ThusiaRestApi.jar

# Send the Dockerfile to AWS S3 bucket
aws s3 cp Dockerfile s3://james.ec2.bucket/Rest_API_JARs/Dockerfile

#terraform -chdir=../AWS-infra/ apply -auto-approve

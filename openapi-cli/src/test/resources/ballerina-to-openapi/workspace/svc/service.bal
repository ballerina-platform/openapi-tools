import ballerina/http;

service /first on new http:Listener(9090) {
    resource function get greeting() returns string {
        return "Hello";
    }
}

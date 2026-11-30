import ballerina/http;
import testorg/types;

service /second on new http:Listener(9091) {
    resource function get orders() returns types:Order[] {
        return [];
    }
}

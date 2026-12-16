
String addNumbers(String number1, String number2) {
    return number1 + number2;
}

int addNumbers(int number1, int number2) {
    return number1 + number2;
}

Function<String, String> updateOne = str->{
    return str+addNumbers("999", "12345");
};

void main() {
    IO.println("Hello World");
    IO.println(addNumbers(123, 456));
    IO.println(addNumbers("123", "456"));
    IO.println(updateOne.apply("abhishek"));
}
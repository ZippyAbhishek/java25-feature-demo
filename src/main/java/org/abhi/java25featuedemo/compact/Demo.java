
String addNumbers(String number1, String number2) {
    return number1 + number2;
}

int addNumbers(int number1, int number2) {
    return number1 + number2;
}

Function<String, String> updateOne = str-> str+addNumbers("999", "12345");

void main() {
    IO.println("Hello World");
    IO.println(addNumbers(123, 456));
    IO.println(addNumbers("123", "456"));
    IO.println(updateOne.apply("abhishek"));
    IO.println(expresrion(2,3,4));
}



public int expresrion (int x , int y , int z){
    return 2*x+2*y+2*z;
}
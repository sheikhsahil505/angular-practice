package com.crud_angular.practice;

import java.util.stream.IntStream;

public class TestA {


    public static void main(String[] args) {
        System.out.println(differenceOfSums(10,3));
//        String name = "aeepddp";
//        IntStream.range(0, name.length() - 1)
//                .filter(a -> (name.charAt(a) != name.charAt(a + 1) && a == 0) || (name.charAt(a) != name.charAt(a + 1) && name.charAt(a) != name.charAt(a - 1)))
//                .findFirst().ifPresent(i -> System.out.println(name.charAt(i)));
    }


    public static int differenceOfSums(int n, int m) {
        int divSum = 0, nonDivSum = 0;
        divSum = IntStream.range(0, n+1).filter(t -> t % m == 0).sum();
        nonDivSum = IntStream.range(0, n+1).filter(t -> t % m != 0).sum();
        System.out.println(nonDivSum+" "+divSum);
        return nonDivSum - divSum;

    }

}
# Java Process Execute Library (P.E.L.)

Intro
-----

Running external commands in Java is an error prone task.
`P.E.L.` helps managing input and output of non-interactive,
external processes as well as error conditions. It uses sensible
defaults, such as throwing an exception if a process terminates
with a non zero exit status.

Getting Started
---------------

if you are using maven add this snippet to your pom:

~~~ .xml
<dependency>
    <groupId>io.f2xy</groupId>
    <artifactId>pel</artifactId>
    <version>1.0</version>
</dependency>
~~~

For the basic use case of just capturing program output there is a static method:

~~~ java
List<String> lines = PE.run("ping", "127.0.0.1");
~~~


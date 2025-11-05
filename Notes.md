# @SequenceGenerator(

    name = "user_seq",
    sequenceName = "user_seq"
)

name = "user_seq"
The internal name used by JPA — must match the one used in @GeneratedValue(generator = "user_seq").

sequenceName = "user_seq"
The name of the actual sequence in your PostgreSQL database.

So when JPA wants to insert a new User, it will run this SQL behind the scenes:
SELECT nextval('user_seq');

## Using Primitive types so it can hold null meaning its not set yet while 0 in primitive can mean its set


create table if not exists Employe (

    id         text not null ,
    userName   text not null ,
    pass       text not null,
    fullName   text not null,
    Email      text not null,
    Role       text not null,
    position   text,
    addres     text,
    constraint PK primary key (id)
);

create table if not exists Account (
    accountNumber  text not null,
    id             text not null,
    accountType    text not null,
    balance        real,
    status         text not null ,
    interstRate    real,
    minBalance     real,
    withdrawalLimt  integer,
    constraint PK primary key (accountNumber),
    constraint FK foreign key (id) references Employe(id)
);

create table if not exists Transactions (
    transactionID      text not null,
    sourceAccount      text not null,
    destinationAccount text not null,
    amount             real not null,
    status             boolean not null,
    constraint PK primary key (transactionID),
    constraint FP foreign key (sourceAccount) references Account(accountNumber),
    constraint FP foreign key (destinationAccount) references Account(accountNumber)
);

--insert into Employe values ();
--select * from Employe where id;
--insert into Transactions values ('25155','22222','22222',20,1)
--select * from Transactions where sourceAccount()
--delete from




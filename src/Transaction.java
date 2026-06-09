public class Transaction {

        private String transactionId;
        private double amount;
        private String sourceAccount;
        private String destinationAccount;
        private String status;

        public Transaction(String transactionId,double amount, String sourceAccount, String destinationAccount, String status) {
            this.transactionId = transactionId;
            this.amount = amount;
            this.sourceAccount = sourceAccount;
            this.destinationAccount = destinationAccount;
            this.status = status;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }



        public void setAmount(double amount) {
            this.amount = amount;
        }

        public void setSourceAccount(String sourceAccount) {
            this.sourceAccount = sourceAccount;
        }

        public void setDestinationAccount(String destinationAccount) {
            this.destinationAccount = destinationAccount;
        }

        public void setStatus(String status) {
            this.status = status;
        }


        public String getTransactionId() {
            return transactionId;
        }



        public double getAmount() {
            return amount;
        }

        public String getSourceAccount() {
            return sourceAccount;
        }

        public String getDestinationAccount() {
            return destinationAccount;
        }

        public String getStatus() {
            return status;
        }


        public String getTransactionDetails() {
            return transactionId + " | "+ amount + " | From: " + sourceAccount + " | To: " + destinationAccount + " | Status: " + status ;
        }


    }

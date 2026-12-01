package server.db.interfaces;

import commonInfo.Role;
import commonInfo.User;

import java.util.List;

/**
 * Operations on the login accounts (table users).
 * Passwords are only stored as a hash and the User objects returned
 * never contain the password
 */
public interface UserManager {
        /**
         * Creates a new account. The email is saved in lower case and the password as a hash.
         * After saving, the id is set in the given object and its password is removed
         * @param user account with email, plain password and role
         * @throws IllegalArgumentException if the email is invalid or already registered, or the password or role is missing
         * @throws IllegalStateException if the database cannot save it
         */
        public void newUser(User user);

        /**
         * Returns all the accounts
         * @return list of users, without passwords
         */
        public List<User> getUsers();

        /**
         * Checks the email and password of a login
         * @param email email typed by the user (upper case and spaces are ignored)
         * @param pass plain password typed by the user
         * @return the user if the password is correct, or null if the email does not exist or the password is wrong
         */
        public User checkPassword(String email, String pass);

        /**
         * Changes the password of an account. The new password is saved as a hash
         * @param user account whose password changes (needs its id)
         * @param newPassword new plain password
         * @throws IllegalArgumentException if the new password is empty
         * @throws IllegalStateException if the database cannot update it
         */
        public void changePassword(User user, String newPassword);

        /**
         * Returns the email of an account
         * @param id id of the user
         * @return email, or null if the user does not exist
         */
        public String getUserMailFromId(Integer id);

        /**
         * Looks for an account by its id
         * @param id id of the user
         * @return the user without password, or null if it does not exist
         */
        public User getUserById(Integer id);

        /**
         * Deletes an account by its id
         * @param id id of the user
         * @throws IllegalStateException if the database cannot delete it
         */
        public void deleteUserById(int id);

        /**
         * Deletes an account. Nothing happens if the user or its id is null
         * @param user account to delete
         */
        public void deleteUser(User user);

        /**
         * Looks for an account by its email
         * @param email email of the user (upper case and spaces are ignored)
         * @return the user without password, or null if it does not exist
         */
        public User getUserByEmail(String email);

        /**
         * Returns the accounts of one type
         * @param role type of account
         * @return list of users with that role (empty if the role is null)
         */
        public List<User> getUsersByRole(Role role);
}

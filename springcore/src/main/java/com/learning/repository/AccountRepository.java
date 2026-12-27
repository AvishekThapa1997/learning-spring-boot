
package com.learning.repository;

import com.learning.model.Account;

import java.util.Optional;

public interface AccountRepository {

	Optional<Account> findById(Long accountId);

	void save(Account account);

}

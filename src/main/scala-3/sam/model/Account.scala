package sam.model

import sam.util.Database

// Abstract base class for all account-like entities
abstract class Account(
                        val id: Option[Int],
                        val email: String,
                        val password: String,
                        val name: String,
                        val isActive: Boolean
                      ) extends Database

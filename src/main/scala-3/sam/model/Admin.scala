package sam.model

import scalikejdbc.*
import sam.util.Database
import sam.util.DateUtil.*
import scala.util.{Try, Success, Failure}
import java.time.LocalDateTime

case class Admin(
                  override val id: Option[Int],
                  override val email: String,
                  override val password: String,
                  override val name: String,
                  role: String,
                  override val isActive: Boolean,
                  val createdDate: LocalDateTime
                ) extends Account(id, email, password, name, isActive)


object Admin extends Database:
  def authenticate(email: String, password: String): Option[Admin] =
    DB readOnly { implicit session =>
      sql"""
      select * from admins where email = ${email} and password = ${password} and isActive = true
      """.map(rs =>
        Admin(
          Some(rs.int("id")),
          rs.string("email"),
          rs.string("password"),
          rs.string("name"),
          rs.string("role"),
          rs.boolean("isActive"),
          rs.string("createdDate").parseLocalDateTime
        )
      ).single.apply()
    }